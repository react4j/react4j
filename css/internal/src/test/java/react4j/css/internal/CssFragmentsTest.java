package react4j.css.internal;

import static org.testng.Assert.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.testng.annotations.Test;

public final class CssFragmentsTest {
    private static final String OWNER = "demo.Rules";
    private static final String FINGERPRINT = "1".repeat(64);

    @Test
    public void sharedSourceContentsRoundTripExactlyWithoutGrowingPerCandidate() {
        String content = "@utility earlier {padding:1rem;}\n/*" + "authored source\n".repeat(2000) + "*/";
        var values = new ArrayList<CssFragments.Fragment>();
        int order = 0;
        for (String candidate : List.of("earlier", "later", "same")) {
            var value = fragment(candidate, "000" + ++order, "1rem");
            String authored = "same".equals(candidate) ? content + "\n/* different */" : content;
            String map = new SourceMap.Writer()
                    .append(value.css(), new SourceMap.Location("rules.css", authored, 0, 0))
                    .map("utility.css");
            var parsed = JsonParser.parseString(map).getAsJsonObject();
            var fragment =
                    new CssFragments.Fragment(candidate, value.orderKey(), value.css(), parsed, value.metadata());
            parsed.addProperty("file", "mutated.css");
            fragment.sourceMap().addProperty("file", "also-mutated.css");
            assertEquals(fragment.sourceMap().get("file").getAsString(), "utility.css");
            values.add(fragment);
        }
        String json = new CssFragments("demo.First", values).json();
        assertEquals(
                JsonParser.parseString(json)
                        .getAsJsonObject()
                        .getAsJsonArray("sourcesContent")
                        .size(),
                2);
        assertTrue(json.length() < 2 * content.length() + 10000);
        var restored = CssFragments.read(json, "demo.First").fragments();
        assertEquals(restored, values);
        for (int i = 0; i < values.size(); i++) {
            assertEquals(
                    restored.get(i).sourceMap().toString(),
                    values.get(i).sourceMap().toString());
        }
        assertEquals(new CssFragments("demo.First", List.of(values.get(2), values.get(0), values.get(1))).json(), json);
        for (var invalidIndex : List.of("-1", "2", "0.5", "2147483648", "1e1000", "\"0\"", "null", "false", "{}")) {
            var invalid = JsonParser.parseString(json).getAsJsonObject();
            invalid.getAsJsonArray("fragments")
                    .get(0)
                    .getAsJsonObject()
                    .getAsJsonArray("sourceContents")
                    .set(0, JsonParser.parseString(invalidIndex));
            expectThrows(IllegalArgumentException.class, () -> CssFragments.read(invalid.toString(), "demo.First"));
        }
        for (String field : List.of("sourcesContent", "sourceContents")) {
            var invalid = JsonParser.parseString(json).getAsJsonObject();
            if ("sourcesContent".equals(field)) {
                invalid.getAsJsonArray(field).set(0, JsonParser.parseString("false"));
            } else {
                invalid.getAsJsonArray("fragments")
                        .get(0)
                        .getAsJsonObject()
                        .getAsJsonArray(field)
                        .remove(0);
            }
            expectThrows(IllegalArgumentException.class, () -> CssFragments.read(invalid.toString(), "demo.First"));
        }
        assertEquals(
                CssFragments.read(new CssFragments("demo.Empty", List.of()).json(), "demo.Empty")
                        .fragments(),
                List.of());
    }

    private static CssResource provider() {
        return new CssResource(
                OWNER,
                CssResource.Kind.UTILITY,
                List.of(),
                List.of(),
                "",
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                FINGERPRINT);
    }

    private static CssFragments.Fragment fragment(String candidate, String order, String value) {
        String name = "utility-" + candidate;
        String css = "." + name + "{padding:" + value + ";}\n";
        var metadata = new CssResource(
                OWNER,
                CssResource.Kind.UTILITY,
                List.of(),
                List.of(),
                "",
                List.of(),
                List.of(new CssResource.Symbol(CssResource.SymbolKind.CLASS, candidate, name, false)),
                List.of(new CssResource.Occurrence(
                        new CssResource.SymbolId(OWNER, CssResource.SymbolKind.CLASS, candidate),
                        1,
                        1 + name.length(),
                        List.of())),
                List.of(),
                FINGERPRINT);
        var map = new SourceMap.Writer()
                .append(
                        css,
                        new SourceMap.Location(
                                "rules.css",
                                "@utility earlier {padding:1rem;} @utility later {padding:2rem;} @utility same"
                                        + " {padding:1rem;}",
                                0,
                                0))
                .map("utility.css");
        return new CssFragments.Fragment(
                candidate, order, css, JsonParser.parseString(map).getAsJsonObject(), metadata);
    }

    private static CssResource consumer(String owner, List<CssFragments.Fragment> fragments) {
        var ids = new ArrayList<CssResource.SymbolId>();
        var values = new ArrayList<String>();
        for (var fragment : fragments) {
            ids.add(new CssResource.SymbolId(OWNER, CssResource.SymbolKind.CLASS, fragment.candidate()));
            values.add("utility-" + fragment.candidate());
        }
        ids.add(new CssResource.SymbolId(owner, CssResource.SymbolKind.CLASS, ""));
        values.add("root-" + owner.substring(owner.lastIndexOf('.') + 1));
        return new CssResource(
                owner,
                CssResource.Kind.COMPONENT,
                List.of(OWNER),
                List.of(),
                "demo.Styled_" + owner.substring(owner.lastIndexOf('.') + 1),
                List.of(new CssResource.Binding(
                        "style", CssResource.SymbolKind.CLASS, String.join(" ", values), List.of(OWNER), ids)),
                List.of(new CssResource.Symbol(CssResource.SymbolKind.CLASS, "", values.get(values.size() - 1), false)),
                List.of(),
                List.of());
    }

    private static void write(Path tree, CssResource metadata, String css) throws Exception {
        var path = tree.resolve(CssResource.path(metadata.owner()));
        Files.createDirectories(path.getParent());
        String name = path.getFileName().toString();
        Files.writeString(path, css + SourceMap.reference(name));
        Files.writeString(
                Path.of(path + ".map"), new SourceMap.Writer().append(css).map(name));
        Files.writeString(Path.of(path + ".json"), metadata.json());
    }

    private static void fragments(Path tree, String consumer, List<CssFragments.Fragment> values) throws Exception {
        Files.writeString(
                tree.resolve(CssResource.path(consumer) + ".fragments.json"),
                new CssFragments(consumer, values).json());
    }

    @Test
    public void actualTreeCollectionDeduplicatesAndOrdersCanonicalCandidateContributions() throws Exception {
        var directory = Files.createTempDirectory("utility-fragments-");
        try {
            var p = Files.createDirectory(directory.resolve("provider"));
            var a = Files.createDirectory(directory.resolve("first"));
            var b = Files.createDirectory(directory.resolve("second"));
            var earlier = fragment("earlier", "0001", "1rem");
            var later = fragment("later", "0002", "2rem");
            write(p, provider(), "");
            write(a, consumer("demo.First", List.of(later, earlier)), "");
            write(b, consumer("demo.Second", List.of(later)), "");
            fragments(a, "demo.First", List.of(later, earlier));
            fragments(b, "demo.Second", List.of(later));
            var first = CssCatalogue.read(List.of(p, a, b));
            var second = CssCatalogue.read(List.of(b, p, a));
            assertEquals(first, second);
            var combined = first.resources().get(OWNER);
            assertNotNull(combined);
            assert null != combined;
            assertEquals(combined.css(), earlier.css() + later.css());
            assertEquals(combined.metadata().fingerprint(), FINGERPRINT);
            assertEquals(combined.metadata().occurrences().size(), 2);
            assertEquals(
                    combined.metadata().occurrences().get(1).start(),
                    earlier.css().length() + 1);
            var names = CssNames.create(first, new CssNames.Policy(true, ""));
            var name = names.entries().stream()
                    .filter(entry -> "later".equals(entry.symbol().name()))
                    .findFirst()
                    .orElseThrow();
            assertEquals(Set.copyOf(name.getters()), Set.of("demo.First#style", "demo.Second#style"));
            assertTrue(
                    combined.map().getAsJsonArray("sourcesContent").toString().contains("@utility earlier"));
            assertEquals(
                    CssFragments.read(new CssFragments("demo.First", List.of(later)).json(), "demo.First")
                            .fragments(),
                    List.of(later));
        } finally {
            delete(directory);
        }
    }

    @Test
    public void mismatchedFingerprintsConflictingBytesAndMissingFragmentsFailWithOrigins() throws Exception {
        var directory = Files.createTempDirectory("utility-fragment-errors-");
        try {
            var p = Files.createDirectory(directory.resolve("provider"));
            var a = Files.createDirectory(directory.resolve("first"));
            var b = Files.createDirectory(directory.resolve("second"));
            var first = fragment("same", "0001", "1rem");
            write(p, provider(), "");
            write(a, consumer("demo.First", List.of(first)), "");
            write(b, consumer("demo.Second", List.of(first)), "");
            fragments(a, "demo.First", List.of(first));
            var changed = new CssFragments.Fragment(
                    first.candidate(),
                    first.orderKey(),
                    first.css(),
                    first.sourceMap(),
                    first.metadata().withFingerprint("2".repeat(64)));
            fragments(b, "demo.Second", List.of(changed));
            var fingerprint = expectThrows(IllegalArgumentException.class, () -> CssCatalogue.read(List.of(p, a, b)));
            assertTrue(String.valueOf(fingerprint.getMessage()).contains("fingerprint mismatch"));
            assertTrue(String.valueOf(fingerprint.getMessage()).contains("demo/Rules.css.json"));
            assertTrue(String.valueOf(fingerprint.getMessage()).contains("Second.css.fragments.json"));
            fragments(b, "demo.Second", List.of(fragment("same", "0001", "3rem")));
            var conflict = expectThrows(IllegalArgumentException.class, () -> CssCatalogue.read(List.of(p, a, b)));
            assertTrue(String.valueOf(conflict.getMessage()).contains("First.css.fragments.json"));
            assertTrue(String.valueOf(conflict.getMessage()).contains("Second.css.fragments.json"));
            Files.delete(a.resolve("demo/First.css.fragments.json"));
            Files.delete(b.resolve("demo/Second.css.fragments.json"));
            var missing = expectThrows(IllegalArgumentException.class, () -> CssCatalogue.read(List.of(p, a, b)));
            assertTrue(String.valueOf(missing.getMessage()).contains("Missing utility expansion fragment"));
            fragments(a, "demo.First", List.of(first));
            expectThrows(IllegalArgumentException.class, () -> CssCatalogue.read(List.of(a)));
        } finally {
            delete(directory);
        }
    }

    @Test
    public void workerMergesCurrentFragmentsWithCurrentProviderOrigins() throws Exception {
        var directory = Files.createTempDirectory("worker-fragments-");
        try {
            var p = Files.createDirectory(directory.resolve("provider"));
            var a = Files.createDirectory(directory.resolve("first"));
            var b = Files.createDirectory(directory.resolve("second"));
            String rules =
                    "@utility-rules; @utility shared {padding:1rem;} @utility unique {padding:2rem;} @utility extra"
                            + " {padding:3rem;}";
            var shared = inlineFragment("shared", "0001", "1rem", rules);
            var unique = inlineFragment("unique", "0002", "2rem", rules);
            write(p, provider(), "");
            write(a, consumer("demo.First", List.of(shared, unique)), "");
            write(b, consumer("demo.Second", List.of(shared)), "");
            fragments(a, "demo.First", List.of(shared, unique));
            fragments(b, "demo.Second", List.of(shared));
            String original = "package demo;\nimport react4j.css.UtilityCssLibrary;\n"
                    + "@UtilityCssLibrary(\"\"\"\n    " + rules + "\"\"\")\nclass Rules {}\n";
            setProviderOrigins(p, rules, original);
            var originalMerge = workerProvider(p, a, b);
            assertEquals(originalMerge.css(), shared.css() + unique.css());
            int ruleColumn = rules.indexOf("@utility unique");
            assertEquals(
                    new SourceMap.Lookup(originalMerge.css(), originalMerge.map())
                            .location(shared.css().length()),
                    new SourceMap.Location("Rules.java", original, 3, 4 + ruleColumn));
            assertEquals(workerProvider(p, b).css(), shared.css());

            String updated = original.replace(
                            "@UtilityCssLibrary(", "// Moved the authored rules.\n@UtilityCssLibrary(")
                    .replace("    @utility-rules;", "        @utility-rules;");
            setProviderOrigins(p, rules, updated);
            var merged = workerProvider(p, a, b);
            assertEquals(merged.css(), originalMerge.css());
            assertEquals(merged.map().getAsJsonArray("sourcesContent").get(0).getAsString(), updated);
            assertEquals(
                    new SourceMap.Lookup(merged.css(), merged.map())
                            .location(shared.css().length()),
                    new SourceMap.Location("Rules.java", updated, 4, 8 + ruleColumn));

            var moved = Files.move(a, directory.resolve("moved"));
            write(p, provider().withFingerprint("2".repeat(64)), "");
            var mismatch = expectThrows(IllegalArgumentException.class, () -> workerProvider(p, moved, b));
            assertTrue(String.valueOf(mismatch.getMessage()).contains("fingerprint mismatch"), mismatch.getMessage());
            assertTrue(String.valueOf(mismatch.getMessage())
                    .contains(moved.resolve("demo/First.css.fragments.json").toString()));
            write(p, provider(), "");
            var changed = inlineFragment("extra", "0003", "3rem", rules);
            write(moved, consumer("demo.First", List.of(shared, changed)), "");
            fragments(moved, "demo.First", List.of(shared, changed));
            assertEquals(workerProvider(p, moved, b).css(), shared.css() + changed.css());

            var renamed = Files.createDirectory(directory.resolve("renamed"));
            write(renamed, consumer("demo.Renamed", List.of(shared)), "");
            Files.copy(b.resolve("demo/Second.css.fragments.json"), renamed.resolve("demo/Renamed.css.fragments.json"));
            var wrongOwner = expectThrows(IllegalArgumentException.class, () -> workerProvider(p, renamed));
            assertTrue(String.valueOf(wrongOwner.getMessage()).contains("requester"), wrongOwner.getMessage());
            fragments(renamed, "demo.Renamed", List.of(shared));
            assertEquals(workerProvider(p, renamed).css(), shared.css());
        } finally {
            delete(directory);
        }
    }

    private static CssFragments.Fragment inlineFragment(String candidate, String order, String value, String rules) {
        var fragment = fragment(candidate, order, value);
        int column = rules.indexOf("@utility " + candidate);
        var map = new SourceMap.Writer().append(fragment.css(), new SourceMap.Location("rules.css", rules, 0, column));
        return new CssFragments.Fragment(
                candidate,
                order,
                fragment.css(),
                JsonParser.parseString(map.map("utility.css")).getAsJsonObject(),
                fragment.metadata());
    }

    private static void setProviderOrigins(Path provider, String rules, String authored) throws Exception {
        var path = provider.resolve(CssResource.path(OWNER) + ".map");
        var map = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        int offset = authored.indexOf(rules);
        String prefix = authored.substring(0, offset);
        var line = (int) prefix.chars().filter(c -> '\n' == c).count();
        int column = offset - prefix.lastIndexOf('\n') - 1;
        var origins = new SourceMap.Writer();
        for (int i = 0; i < rules.length(); i++) {
            origins.append(rules.substring(i, i + 1), new SourceMap.Location("Rules.java", authored, line, column + i));
        }
        SourceMap.addInput(
                map,
                "rules.css",
                rules,
                JsonParser.parseString(origins.map("rules.css")).getAsJsonObject());
        Files.writeString(path, map.toString());
    }

    private static CssCatalogue.Resource workerProvider(Path... trees) throws Exception {
        var inputs = new JsonArray();
        for (var tree : trees) {
            try (var paths = Files.walk(tree)) {
                paths.filter(Files::isRegularFile).forEach(path -> {
                    var entry = new JsonObject();
                    entry.addProperty("path", path.toString());
                    inputs.add(entry);
                });
            }
        }
        var request = new JsonObject();
        request.add("inputs", inputs);
        request.add("arguments", new JsonArray());
        var response = new StringWriter();
        var result = new ArrayList<CssCatalogue>();
        CssWorker.serve(
                new BufferedReader(new StringReader(request + "\n")),
                new BufferedWriter(response),
                ignored -> result.add(CssCatalogue.read(List.of(trees))));
        var reply = JsonParser.parseString(response.toString()).getAsJsonObject();
        if (0 != reply.get("exitCode").getAsInt()) {
            throw new IllegalArgumentException(reply.get("output").getAsString());
        }
        return Objects.requireNonNull(result.get(0).resources().get(OWNER));
    }

    @Test
    public void fragmentsRejectMalformedSchemasAndNonCanonicalCandidates() {
        var fragment = fragment("same", "0001", "1rem");
        String json = new CssFragments("demo.First", List.of(fragment)).json();
        for (var invalid : List.of(
                "{}",
                "null",
                "[]",
                json.replace("\"version\":2,", "\"version\":1,"),
                json.replace("demo.First", "demo.Foreign"))) {
            expectThrows(IllegalArgumentException.class, () -> CssFragments.read(invalid, "demo.First"));
        }
        expectThrows(IllegalArgumentException.class, () -> new CssFragments("demo.First", List.of(fragment, fragment)));
        expectThrows(
                IllegalArgumentException.class,
                () -> new CssFragments.Fragment(
                        "other", "0001", fragment.css(), fragment.sourceMap(), fragment.metadata()));
        expectThrows(
                IllegalArgumentException.class,
                () -> new CssFragments.Fragment("same", "", fragment.css(), fragment.sourceMap(), fragment.metadata()));
        expectThrows(
                IllegalArgumentException.class,
                () -> new CssFragments.Fragment(
                        "same",
                        "0001",
                        fragment.css(),
                        fragment.sourceMap(),
                        fragment.metadata().withFingerprint("")));
        var map = fragment.sourceMap();
        map.addProperty("version", 4);
        expectThrows(
                IllegalArgumentException.class,
                () -> new CssFragments.Fragment("same", "0001", fragment.css(), map, fragment.metadata()));
        expectThrows(
                IllegalArgumentException.class,
                () -> CssResource.read(provider().json().replace("\"version\":11", "\"version\":10"), OWNER));
    }

    private static void delete(Path directory) throws Exception {
        try (var files = Files.walk(directory)) {
            for (var file : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(file);
            }
        }
    }
}
