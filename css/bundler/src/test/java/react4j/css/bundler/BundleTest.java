package react4j.css.bundler;

import static org.testng.Assert.*;

import com.google.debugging.sourcemap.SourceMapConsumerV3;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.helger.css.decl.CSSKeyframesRule;
import com.helger.css.reader.CSSReader;
import com.helger.css.reader.CSSReaderSettings;
import com.helger.css.reader.errorhandler.ThrowingCSSParseErrorHandler;
import com.helger.css.writer.CSSWriterSettings;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import react4j.css.internal.CssCatalogue;
import react4j.css.internal.CssLink;
import react4j.css.internal.CssNames;
import react4j.css.internal.CssResource;
import react4j.css.internal.CssSyntax;
import react4j.css.internal.CssWorker;
import react4j.css.internal.SourceMap;

public final class BundleTest {
    private @Nullable Path directory;

    @BeforeMethod
    public void prepare() throws Exception {
        directory = Files.createTempDirectory("css-bundle-test-");
    }

    @AfterMethod
    public void clean() throws Exception {
        try (var files = Files.walk(dir())) {
            for (var path : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    private Path dir() {
        return Objects.requireNonNull(directory);
    }

    private Path tree(String name) throws Exception {
        return Files.createDirectories(dir().resolve(name));
    }

    private static void component(Path tree, String name, String css) throws IOException {
        var mapped = new SourceMap.Writer()
                .append(css, new SourceMap.Location(name + ".java", "class A {\n  // " + css + "\n}\n", 1, 5));
        Path path = tree.resolve(name + ".css");
        Files.createDirectories(Objects.requireNonNull(path.getParent()));
        Files.writeString(path, css + SourceMap.reference(path.getFileName().toString()));
        Files.writeString(Path.of(path + ".map"), mapped.map(path.getFileName().toString()));
        Files.writeString(
                Path.of(path + ".json"),
                metadata(name.replace('/', '.'), CssResource.Kind.COMPONENT, List.of(), List.of(), true)
                        .json());
    }

    private static CssResource metadata(
            String owner, CssResource.Kind kind, List<String> dependencies, List<String> includes, boolean bindings) {
        return new CssResource(
                owner,
                kind,
                dependencies,
                includes,
                bindings ? owner + "Styled" : "",
                bindings
                        ? List.of(new CssResource.Binding(
                                "property",
                                CssResource.SymbolKind.PROPERTY,
                                "--example",
                                List.of(),
                                List.of(new CssResource.SymbolId(owner, CssResource.SymbolKind.PROPERTY, "example"))))
                        : List.of(),
                bindings
                        ? List.of(new CssResource.Symbol(CssResource.SymbolKind.PROPERTY, "example", "--example", true))
                        : List.of(),
                List.of(),
                List.of());
    }

    @Test
    public void variantsRejectRawCollisionsWithoutChangingTheLinkedTable() throws Exception {
        String css = ".readable-root.readable-modifier{color:red;}";
        var id = new CssResource.SymbolId("Button", CssResource.SymbolKind.CLASS, "");
        var modifier = new CssResource.SymbolId("Button", CssResource.SymbolKind.CLASS, "success");
        var metadata = new CssResource(
                "Button",
                CssResource.Kind.COMPONENT,
                List.of(),
                List.of(),
                "Styled_Button",
                List.of(new CssResource.Binding(
                        "success",
                        CssResource.SymbolKind.CLASS,
                        "readable-root readable-modifier",
                        List.of(),
                        List.of(id, modifier))),
                List.of(
                        new CssResource.Symbol(CssResource.SymbolKind.CLASS, "", "readable-root", false),
                        new CssResource.Symbol(CssResource.SymbolKind.CLASS, "success", "readable-modifier", false)),
                List.of(
                        new CssResource.Occurrence(id, 1, 14, List.of()),
                        new CssResource.Occurrence(modifier, 15, 32, List.of())),
                List.of());
        var resource = new CssCatalogue.Resource(
                metadata,
                css,
                JsonParser.parseString(new SourceMap.Writer().append(css).map("Button.css"))
                        .getAsJsonObject());
        var catalogue = new CssCatalogue(Map.of("Button", resource), "1".repeat(64), Map.of());
        var link = CssLink.create(catalogue, "//:app", true);
        String original = link.json();
        Path shared = dir().resolve("shared.css");
        for (var raw : List.of(
                ".a{color:blue;}",
                "[class~=a]{color:blue;}",
                "[CLASS=A i]{color:blue;}",
                "[class^='a ']{color:blue;}",
                "[class$=' b']{color:blue;}",
                "[class*='a b']{color:blue;}",
                "[class|='a b']{color:blue;}")) {
            Files.writeString(shared, raw);
            var error = expectThrows(
                    IllegalArgumentException.class,
                    () -> Bundle.assemble(
                            catalogue, List.of(shared), List.of(), "app.css", link, Set.of("Button#success")));
            assertTrue(String.valueOf(error.getMessage()).contains("shared.css: raw CSS"));
        }
        assertEquals(link.json(), original);
        assertTrue(Bundle.assemble(catalogue, List.of(), List.of(), "app.css", link, Set.of("Button#success"))
                .css()
                .contains(".a.b{color:red;}"));
        var prefixed = CssLink.create(catalogue, "//:prefixed", true, new CssNames.Policy(true, "app-"));
        assertTrue(Bundle.assemble(catalogue, List.of(shared), List.of(), "app.css", prefixed, Set.of("Button#success"))
                .css()
                .contains(".app-a.app-b{color:red;}"));
        var readable = CssLink.create(catalogue, "//:readable", true, new CssNames.Policy(false, ""));
        assertTrue(Bundle.assemble(catalogue, List.of(shared), List.of(), "app.css", readable, Set.of("Button#success"))
                .css()
                .contains(".readable-root.readable-modifier{color:red;}"));
    }

    @Test
    public void utilityLibrariesKeepPrivateLayerOrdersAndMappedOffsetsBeforeComponents() throws Exception {
        var resources = new TreeMap<String, CssCatalogue.Resource>();
        for (var entry : Map.of(
                        "demo.A",
                        "@layer first,second;\n@layer first{.a-tone{color:red;}}\n@layer second{.a-tone{color:blue;}}",
                        "demo.B",
                        "@layer second,first;\n@layer first{.b-tone{color:green;}}",
                        "demo.Empty",
                        "")
                .entrySet()) {
            var mapped = new SourceMap.Writer();
            int sourceLine = 0;
            int sourceColumn = 0;
            for (int offset = 0; offset < entry.getValue().length(); offset++) {
                char character = entry.getValue().charAt(offset);
                mapped.append(
                        String.valueOf(character),
                        new SourceMap.Location(entry.getKey() + ".css", entry.getValue(), sourceLine, sourceColumn));
                if ('\n' == character) {
                    sourceLine++;
                    sourceColumn = 0;
                } else {
                    sourceColumn++;
                }
            }
            resources.put(
                    entry.getKey(),
                    new CssCatalogue.Resource(
                            metadata(entry.getKey(), CssResource.Kind.UTILITY, List.of(), List.of(), false),
                            entry.getValue(),
                            JsonParser.parseString(mapped.map(entry.getKey() + ".css"))
                                    .getAsJsonObject()));
        }
        String css = ".root{color:black;}";
        var mapped = new SourceMap.Writer().append(css, new SourceMap.Location("Consumer.java", css, 0, 0));
        resources.put(
                "demo.Consumer",
                new CssCatalogue.Resource(
                        metadata(
                                "demo.Consumer",
                                CssResource.Kind.COMPONENT,
                                List.of("demo.A", "demo.B", "demo.Empty"),
                                List.of(),
                                true),
                        css,
                        JsonParser.parseString(mapped.map("Consumer.css")).getAsJsonObject()));
        var result = Bundle.assemble(
                new CssCatalogue(resources, "1".repeat(64), Map.of()), List.of(), List.of(), "app.css", null, Set.of());
        var layers =
                new CssSyntax(result.css(), 0).parse(CssSyntax.Mode.PROCESSED).getAllLayerRules();
        assertEquals(layers.get(0).getAllSelectors(), List.of("shared", "utilities", "components"));
        assertEquals(layers.get(1).getAllSelectors(), List.of("utilities"));
        var libraries = layers.get(1).getAllLayerRules();
        assertEquals(libraries.size(), 2);
        assertNotEquals(libraries.get(0).getAllSelectors(), libraries.get(1).getAllSelectors());
        assertEquals(libraries.get(0).getAllLayerRules().get(0).getAllSelectors(), List.of("first", "second"));
        assertEquals(libraries.get(1).getAllLayerRules().get(0).getAllSelectors(), List.of("second", "first"));
        assertEquals(layers.get(2).getAllSelectors(), List.of("components"));
        var consumer = new SourceMapConsumerV3();
        consumer.parse(result.map());
        for (var pair : Map.of(".a-tone", "demo.A.css", ".b-tone", "demo.B.css", ".root", "Consumer.java")
                .entrySet()) {
            int at = result.css().indexOf(pair.getKey());
            int line = (int) result.css()
                            .substring(0, at)
                            .chars()
                            .filter(c -> '\n' == c)
                            .count()
                    + 1;
            int column = at - result.css().lastIndexOf('\n', at - 1);
            var origin = Objects.requireNonNull(consumer.getMappingForLine(line, column));
            assertEquals(origin.getOriginalFile(), pair.getValue());
            assertEquals(origin.getLineNumber(), ".root".equals(pair.getKey()) ? 1 : 2);
            assertEquals(origin.getColumnPosition(), ".root".equals(pair.getKey()) ? 1 : 14);
        }
    }

    @Test
    public void assemblyDeduplicatesTreesSortsOwnersAndComposesReadableMaps() throws Exception {
        Path one = tree("one");
        Path two = tree("two");
        component(one, "demo/Z", ".z{color:green;}");
        component(two, "demo/A", ".a{color:red;}");
        Files.writeString(one.resolve("unused.js"), "ignored");
        Files.writeString(one.resolve("unused.js.map"), "ignored");
        Path shared = dir().resolve("base.css");
        String original = "button {\r\n  color: blue;\r\n}\r\n";
        Files.writeString(shared, original);
        var result = Bundle.assemble(List.of(one, two, one), List.of(shared), List.of(), "application.css");
        assertEquals(result, Bundle.assemble(List.of(two, one), List.of(shared), List.of(), "application.css"));
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(
                result.css(), new CSSReaderSettings().setCustomErrorHandler(new ThrowingCSSParseErrorHandler())));
        var layers = sheet.getAllLayerRules();
        assertEquals(layers.size(), 3);
        assertEquals(layers.get(0).getAllSelectors(), List.of("shared", "utilities", "components"));
        assertEquals(layers.get(1).getAllSelectors(), List.of("shared"));
        assertEquals(layers.get(1).getRuleCount(), 1);
        assertEquals(layers.get(2).getAllSelectors(), List.of("components"));
        assertEquals(layers.get(2).getRuleCount(), 2);
    }

    @Test
    public void layersAndSourceMapSectionsRetainInputOrder() throws Exception {
        Path one = tree("one");
        component(one, "demo/Z", ".z{color:green;}");
        component(one, "demo/A", ".a{color:red;}");
        Path first = dir().resolve("first.css");
        Path second = dir().resolve("second.css");
        Files.writeString(first, "button { color: red; }\r\n");
        Files.writeString(second, "@media screen { button { color: blue; } }\n");
        var result = Bundle.assemble(List.of(one), List.of(first, second), List.of(), "app.css");
        assertTrue(result.css().indexOf("color: red") < result.css().indexOf("@media"));
        assertTrue(result.css().indexOf(".a{") < result.css().indexOf(".z{"));
        var parsed = JsonParser.parseString(result.map()).getAsJsonObject();
        assertEquals(parsed.get("file").getAsString(), "app.css");
        assertEquals(parsed.getAsJsonArray("sections").size(), 4);
        assertEquals(
                parsed.getAsJsonArray("sections")
                        .get(0)
                        .getAsJsonObject()
                        .getAsJsonObject("map")
                        .getAsJsonArray("sourcesContent")
                        .get(0)
                        .getAsString(),
                Files.readString(first));
        var consumer = new SourceMapConsumerV3();
        consumer.parse(result.map());
        int start = result.css().indexOf(".z{");
        int line = (int) result.css()
                        .substring(0, start)
                        .chars()
                        .filter(c -> '\n' == c)
                        .count()
                + 1;
        var original = Objects.requireNonNull(consumer.getMappingForLine(line, 1));
        assertEquals(original.getOriginalFile(), "demo/Z.java");
        assertEquals(original.getLineNumber(), 2);
        assertEquals(original.getColumnPosition(), 6);
    }

    @Test
    public void emptyInputsRetainPrecedenceWithoutEmptyLayers() throws Exception {
        Path empty = tree("empty");
        Path shared = dir().resolve("comments.css");
        Files.writeString(shared, "/* comments */");
        component(empty, "Empty", "");
        for (var result : List.of(
                Bundle.assemble(List.of(), List.of(), List.of(), "empty.css"),
                Bundle.assemble(List.of(empty), List.of(shared), List.of(), "empty.css"))) {
            assertEquals(result.css(), "@layer shared,utilities,components;\n");
            assertEquals(
                    JsonParser.parseString(result.map())
                            .getAsJsonObject()
                            .getAsJsonArray("sections")
                            .size(),
                    0);
        }
    }

    @Test
    public void sharedInputsAcceptExplicitGlobalLayersAndImportantButRejectUnsupportedRules() throws Exception {
        Path shared = dir().resolve("bad.css");
        for (var css :
                List.of("@import 'missing.css';", "@scope (.root) { body { color: red; } }", "button { color red; }")) {
            Files.writeString(shared, css);
            var error = expectThrows(
                    IllegalArgumentException.class,
                    () -> Bundle.assemble(List.of(), List.of(shared), List.of(), "app.css"));
            assertTrue(String.valueOf(error.getMessage()).startsWith(shared.toString()), error.getMessage());
        }
        Files.writeString(shared, "@supports (color:red) {\n  color:red;\n}");
        var declaration = expectThrows(
                IllegalArgumentException.class,
                () -> Bundle.assemble(List.of(), List.of(shared), List.of(), "app.css"));
        String message = String.valueOf(declaration.getMessage());
        assertTrue(message.startsWith(shared + ":2:3:"), message);
        assertTrue(message.contains("requires an enclosing style rule"), message);
        String globals = "@layer defaults { button { color:red!important; } }";
        Files.writeString(shared, globals);
        assertEquals(
                Bundle.assemble(List.of(), List.of(shared), List.of(), "app.css")
                        .css(),
                "@layer shared,utilities,components;\n@layer shared{\n" + globals + "\n}\n");
    }

    @Test
    public void rejectsMissingConflictingAndMalformedResourcePairs() throws Exception {
        Path one = tree("one");
        Path two = tree("two");
        component(one, "A", ".a{color:red;}");
        component(two, "A", ".a{color:red;}");
        var duplicate = expectThrows(
                IllegalArgumentException.class,
                () -> Bundle.assemble(List.of(one, two), List.of(), List.of(), "app.css"));
        assertTrue(String.valueOf(duplicate.getMessage()).contains("Duplicate CSS resource"));
        Files.delete(two.resolve("A.css.map"));
        expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(two), List.of(), List.of(), "app.css"));
        Files.delete(two.resolve("A.css"));
        Files.writeString(two.resolve("A.css.map"), "{}");
        expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(two), List.of(), List.of(), "app.css"));
        Path map = one.resolve("A.css.map");
        for (var invalid : List.of("{", "[]", "{}", "{\"version\":2}", "{\"version\":3,\"file\":\"wrong.css\"}")) {
            Files.writeString(map, invalid);
            expectThrows(
                    IllegalArgumentException.class,
                    () -> Bundle.assemble(List.of(one), List.of(), List.of(), "app.css"));
        }
        component(one, "A", ".a{color:red;}");
        Files.writeString(one.resolve("A.css"), ".a{color:red;}");
        expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(one), List.of(), List.of(), "app.css"));
    }

    @Test
    public void commandUsesExplicitOutputNamesAndRejectsInvalidArguments() throws Exception {
        Path css = dir().resolve("theme.css");
        Path map = dir().resolve("theme.map");
        Path input = tree("input");
        component(input, "A", ".a{color:red;}");
        Path shared = dir().resolve("base.css");
        Files.writeString(shared, "button { color: blue; }");
        Path arguments = dir().resolve("arguments");
        Files.writeString(
                arguments,
                String.join(
                        "\n",
                        "--css",
                        css.toString(),
                        "--map",
                        map.toString(),
                        "--input",
                        input.toString(),
                        "--shared",
                        shared.toString()));
        Bundle.main(new String[] {"@" + arguments});
        assertTrue(Files.readString(css).endsWith("/*# sourceMappingURL=theme.map */\n"));
        assertEquals(
                JsonParser.parseString(Files.readString(map))
                        .getAsJsonObject()
                        .get("file")
                        .getAsString(),
                "theme.css");
        for (var args : List.of(
                List.of("--css"),
                List.<String>of(),
                List.of("--unknown", "x"),
                List.of("--css", "x", "--css", "y"),
                List.of("--css", "x", "--map", "x"))) {
            expectThrows(IllegalArgumentException.class, () -> Bundle.run(args));
        }
    }

    @Test
    public void completeLinkCommandRejectsStaleJavaScriptCatalogueAndIncompleteEvidence() throws Exception {
        Path input = tree("linked");
        component(input, "Button", ".root{color:red;}");
        var link = CssLink.create(CssCatalogue.read(List.of(input)), "//:app", true);
        Path javascript = dir().resolve("app.js");
        Path config = dir().resolve("config.json");
        Path report = dir().resolve("live.json");
        Files.writeString(javascript, "window.result = '--example';");
        Files.writeString(config, link.json());
        Files.writeString(report, link.report(Set.of("Button#property"), CssLink.digest(javascript)));
        var arguments = List.of(
                "--css",
                dir().resolve("app.css").toString(),
                "--map",
                dir().resolve("app.css.map").toString(),
                "--input",
                input.toString(),
                "--link-config",
                config.toString(),
                "--liveness",
                report.toString(),
                "--javascript",
                javascript.toString(),
                "--link",
                "//:app");
        Bundle.run(arguments);
        assertTrue(Files.readString(dir().resolve("app.css")).contains(".root{color:red;}"));
        Files.writeString(javascript, "window.result = 'changed JavaScript, same CSS';");
        var stale = expectThrows(IllegalArgumentException.class, () -> Bundle.run(arguments));
        assertTrue(String.valueOf(stale.getMessage()).contains("does not match this JavaScript link"));
        Files.writeString(javascript, "window.result = '--example';");
        Files.writeString(config, link.json().replace("//:app", "//:other"));
        expectThrows(IllegalArgumentException.class, () -> Bundle.run(arguments));
        Files.writeString(config, link.json());
        component(input, "Button", ".root{color:blue;}");
        expectThrows(IllegalArgumentException.class, () -> Bundle.run(arguments));
        component(input, "Button", ".root{color:red;}");
        for (var option : List.of("--link-config", "--liveness", "--javascript", "--link")) {
            var incomplete = new ArrayList<>(arguments);
            int index = incomplete.indexOf(option);
            incomplete.remove(index);
            incomplete.remove(index);
            expectThrows(IllegalArgumentException.class, () -> Bundle.run(incomplete));
        }
        var repeated = new ArrayList<>(arguments);
        repeated.addAll(List.of("--link", "//:app"));
        expectThrows(IllegalArgumentException.class, () -> Bundle.run(repeated));
        Files.delete(report);
        expectThrows(IOException.class, () -> Bundle.run(arguments));
    }

    @Test
    public void workerRechecksJavaScriptConfigurationResourcesAndSharedStyles() throws Exception {
        Path input = tree("worker");
        component(input, "Button", ".root{color:red;}");
        var link = CssLink.create(CssCatalogue.read(List.of(input)), "//:app", true);
        Path javascript = dir().resolve("app.js");
        Path config = dir().resolve("config.json");
        Path report = dir().resolve("live.json");
        Path shared = dir().resolve("base.css");
        Path css = dir().resolve("app.css");
        Files.writeString(javascript, "window.result = 'first';");
        Files.writeString(config, link.json());
        Files.writeString(report, link.report(Set.of("Button#property"), CssLink.digest(javascript)));
        Files.writeString(shared, "body{color:red;}");
        var arguments = List.of(
                "--css",
                css.toString(),
                "--map",
                dir().resolve("app.css.map").toString(),
                "--input",
                input.toString(),
                "--shared",
                shared.toString(),
                "--link-config",
                config.toString(),
                "--liveness",
                report.toString(),
                "--javascript",
                javascript.toString(),
                "--link",
                "//:app");
        var inputs = new JsonArray();
        try (var paths = Files.walk(dir())) {
            for (var path : paths.filter(Files::isRegularFile).toList()) {
                var entry = new JsonObject();
                entry.addProperty("path", path.toString());
                inputs.add(entry);
            }
        }
        var requests = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            var request = new JsonObject();
            request.addProperty("requestId", i);
            var args = new JsonArray();
            var current = new ArrayList<>(arguments);
            if (3 == i) {
                current.set(current.size() - 1, "//:other");
            }
            current.forEach(args::add);
            request.add("arguments", args);
            request.add("inputs", inputs);
            requests.append(request).append('\n');
        }
        var responses = new ByteArrayOutputStream();
        var stdin = System.in;
        var stdout = System.out;
        var catalogues = new ArrayList<CssCatalogue>();
        int[] next = {0};
        try (var output = new PrintStream(responses, false, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(requests.toString().getBytes(StandardCharsets.UTF_8)));
            System.setOut(output);
            CssWorker.run(new String[] {"--persistent_worker"}, args -> {
                int index = next[0]++;
                switch (index) {
                    case 1 -> Files.writeString(javascript, "window.result = 'changed';");
                    case 2 ->
                        Files.writeString(report, link.report(Set.of("Button#property"), CssLink.digest(javascript)));
                    case 4 -> Files.writeString(config, link.json().replace("//:app", "//:other"));
                    case 5 -> {
                        Files.writeString(config, link.json());
                        component(input, "Button", ".root{color:blue;}");
                    }
                    case 6 -> component(input, "Button", ".root{color:red;}");
                    case 7 -> Files.writeString(shared, "body{color:blue;}");
                    default -> {}
                }
                catalogues.add(CssCatalogue.read(List.of(input)));
                Bundle.run(args);
            });
        } finally {
            System.setIn(stdin);
            System.setOut(stdout);
        }
        var lines = responses
                .toString(StandardCharsets.UTF_8)
                .lines()
                .map(line -> JsonParser.parseString(line).getAsJsonObject())
                .toList();
        assertEquals(lines.size(), 8);
        for (int i = 0; i < lines.size(); i++) {
            assertEquals(
                    lines.get(i).get("exitCode").getAsInt(),
                    Set.of(1, 3, 4, 5).contains(i) ? 1 : 0,
                    lines.get(i).toString());
        }
        assertTrue(lines.get(1).get("output").getAsString().contains("does not match this JavaScript link"));
        for (int i : List.of(3, 4, 5)) {
            assertTrue(lines.get(i).get("output").getAsString().contains("does not match this link and catalogue"));
        }
        assertSame(catalogues.get(0), catalogues.get(1));
        assertNotSame(catalogues.get(4), catalogues.get(5));
        assertSame(catalogues.get(6), catalogues.get(7));
        assertTrue(Files.readString(css).contains("body{color:blue;}"));
    }

    private static void resource(Path tree, String owner, CssResource.Kind kind, String css, String... dependencies)
            throws Exception {
        component(tree, owner.replace('.', '/'), css);
        Files.writeString(
                tree.resolve(CssResource.path(owner) + ".json"),
                metadata(owner, kind, List.of(dependencies), List.of(dependencies), false)
                        .json());
    }

    @Test
    public void propertyDependenciesCrossKindsAndAllowMixedCycles() throws Exception {
        Path input = tree("properties");
        resource(input, "Button", CssResource.Kind.COMPONENT, ".button{animation-name:pulse;}", "Pulse");
        resource(input, "Pulse", CssResource.Kind.KEYFRAMES, "@keyframes pulse{to{color:var(--accent);}}", "Theme");
        resource(input, "Defaults", CssResource.Kind.GLOBAL, "body{--accent:red;}");
        resource(input, "Theme", CssResource.Kind.GLOBAL, "body{--accent:blue;}", "Defaults", "Button");
        // Property dependencies do not impose the acyclic global-inclusion contract.
        Files.writeString(
                input.resolve("Theme.css.json"),
                metadata("Theme", CssResource.Kind.GLOBAL, List.of("Defaults", "Button"), List.of(), false)
                        .json());
        resource(input, "Unused", CssResource.Kind.GLOBAL, "body{--unused:pink;}");
        var result = Bundle.assemble(List.of(input), List.of(), List.of(), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        var rules = sheet.getAllLayerRules().get(1).getAllStyleRules();
        assertEquals(rules.size(), 2);
        assertEquals(
                rules.stream()
                        .map(rule -> Objects.requireNonNull(rule.getDeclarationOfPropertyName("--accent"))
                                .getExpression()
                                .getAsCSSString(new CSSWriterSettings(true), 0))
                        .toList(),
                List.of("red", "blue"));
        assertEquals(sheet.getAllLayerRules().get(2).getRuleCount(), 2);
        assertFalse(result.css().contains("pink"));
        Files.writeString(
                input.resolve("Defaults.css.json"),
                metadata("Defaults", CssResource.Kind.GLOBAL, List.of("Theme"), List.of(), false)
                        .json());
        assertEquals(
                Bundle.assemble(List.of(input), List.of(), List.of(), "app.css").css(), result.css());
    }

    @Test
    public void propertyCyclesCannotReverseExplicitGlobalInclusionOrder() throws Exception {
        Path input = tree("mixed-order");
        resource(input, "A", CssResource.Kind.GLOBAL, "body{color:red;}", "B");
        resource(input, "B", CssResource.Kind.GLOBAL, "body{color:blue;}", "A");
        Files.writeString(
                input.resolve("B.css.json"),
                metadata("B", CssResource.Kind.GLOBAL, List.of("A"), List.of(), false)
                        .json());
        for (var root : List.of("A", "B")) {
            var result = Bundle.assemble(List.of(input), List.of(), List.of(root), "app.css");
            var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
            assertEquals(
                    sheet.getAllLayerRules().get(1).getAllStyleRules().stream()
                            .map(rule -> Objects.requireNonNull(rule.getDeclarationOfPropertyName("color"))
                                    .getExpression()
                                    .getAsCSSString(new CSSWriterSettings(true), 0))
                            .toList(),
                    List.of("blue", "red"));
        }
    }

    @Test
    public void javaBindingsRootResourceDefinitionsAndTheirDependencies() throws Exception {
        Path input = tree("bindings");
        resource(input, "Pulse", CssResource.Kind.KEYFRAMES, "@keyframes pulse{to{opacity:1;}}", "Defaults");
        resource(input, "Defaults", CssResource.Kind.GLOBAL, "body{--accent:red;}");
        assertEquals(
                Bundle.assemble(List.of(input), List.of(), List.of(), "app.css").css(),
                "@layer shared,utilities,components;\n");
        Files.writeString(
                input.resolve("Pulse.css.json"),
                metadata("Pulse", CssResource.Kind.KEYFRAMES, List.of("Defaults"), List.of(), true)
                        .json());
        var result = Bundle.assemble(List.of(input), List.of(), List.of(), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        assertEquals(sheet.getAllLayerRules().get(1).getAllStyleRules().size(), 1);
        assertEquals(sheet.getAllLayerRules().get(2).getAllKeyframesRules().size(), 1);
        Files.writeString(
                input.resolve("Pulse.css.json"),
                metadata("Pulse", CssResource.Kind.KEYFRAMES, List.of("Defaults"), List.of(), false)
                        .json());
        Files.writeString(
                input.resolve("Defaults.css.json"),
                metadata("Defaults", CssResource.Kind.GLOBAL, List.of(), List.of(), true)
                        .json());
        var global = Objects.requireNonNull(CSSReader.readFromStringReader(
                Bundle.assemble(List.of(input), List.of(), List.of(), "app.css").css(), new CSSReaderSettings()));
        assertEquals(global.getAllLayerRules().size(), 2);
        assertEquals(global.getAllLayerRules().get(1).getAllStyleRules().size(), 1);
    }

    @Test
    public void sharedKeyframesAreIncludedOnceOnlyWhenReferenced() throws Exception {
        Path input = tree("shared");
        resource(input, "demo.Pulse", CssResource.Kind.KEYFRAMES, "@keyframes pulse{from{opacity:0;}to{opacity:1;}}");
        resource(input, "demo.Unused", CssResource.Kind.KEYFRAMES, "@keyframes unused{from{opacity:0;}}");
        resource(input, "demo.A", CssResource.Kind.COMPONENT, ".a{animation-name:pulse;}", "demo.Pulse");
        resource(input, "demo.B", CssResource.Kind.COMPONENT, ".b{animation:pulse 1s;}", "demo.Pulse");
        var result = Bundle.assemble(List.of(input, input), List.of(), List.of(), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        var layer = sheet.getAllLayerRules().get(1);
        assertEquals(
                layer.getAllRules().stream()
                        .filter(rule -> rule instanceof CSSKeyframesRule)
                        .count(),
                1L);
        assertEquals(layer.getAllStyleRules().size(), 2);
        assertFalse(result.css().contains("unused"));
        assertEquals(
                JsonParser.parseString(result.map())
                        .getAsJsonObject()
                        .getAsJsonArray("sections")
                        .size(),
                3);
        assertEquals(result, Bundle.assemble(List.of(input), List.of(), List.of(), "app.css"));
        Files.delete(input.resolve("demo/A.css"));
        Files.delete(input.resolve("demo/A.css.map"));
        Files.delete(input.resolve("demo/A.css.json"));
        Files.delete(input.resolve("demo/B.css"));
        Files.delete(input.resolve("demo/B.css.map"));
        Files.delete(input.resolve("demo/B.css.json"));
        assertEquals(
                Bundle.assemble(List.of(input), List.of(), List.of(), "app.css").css(),
                "@layer shared,utilities,components;\n");
    }

    @Test
    public void missingResourcesAndGlobalInclusionCyclesFail() throws Exception {
        Path input = tree("graph");
        resource(input, "A", CssResource.Kind.COMPONENT, ".a{color:red;}", "Missing");
        var missing = expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(input), List.of(), List.of(), "app.css"));
        assertTrue(String.valueOf(missing.getMessage()).contains("Missing CSS dependency: Missing"));
        resource(input, "Missing", CssResource.Kind.COMPONENT, ".b{color:blue;}");
        assertTrue(Bundle.assemble(List.of(input), List.of(), List.of(), "app.css")
                .css()
                .contains(".b{color:blue;}"));
        resource(input, "Missing", CssResource.Kind.GLOBAL, "body{color:red;}", "Other");
        resource(input, "Other", CssResource.Kind.GLOBAL, "body{color:blue;}", "Missing");
        var cycle = expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(input), List.of(), List.of(), "app.css"));
        assertTrue(String.valueOf(cycle.getMessage()).contains("Cyclic global CSS inclusion"));
        Files.writeString(input.resolve("A.css.json"), "{}");
        expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(input), List.of(), List.of(), "app.css"));
        Files.delete(input.resolve("A.css.json"));
        var absent = expectThrows(
                IllegalArgumentException.class, () -> Bundle.assemble(List.of(input), List.of(), List.of(), "app.css"));
        assertTrue(String.valueOf(absent.getMessage()).contains("Missing CSS source map or metadata"));
    }

    @Test
    public void globalsAreExplicitOrderedRootsWithDependencyFirstDeduplication() throws Exception {
        Path input = tree("globals");
        resource(input, "Base", CssResource.Kind.GLOBAL, "body{color:red;}");
        resource(input, "Theme", CssResource.Kind.GLOBAL, "body{color:blue;}", "Base");
        resource(input, "Other", CssResource.Kind.GLOBAL, "body{color:green;}");
        resource(input, "Empty", CssResource.Kind.GLOBAL, "");
        Path legacy = dir().resolve("legacy.css");
        Files.writeString(legacy, "body{color:black;}");
        assertEquals(
                Bundle.assemble(List.of(input), List.of(), List.of(), "app.css").css(),
                "@layer shared,utilities,components;\n");
        var result =
                Bundle.assemble(List.of(input), List.of(legacy), List.of("Theme", "Base", "Theme", "Empty"), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        var layers = sheet.getAllLayerRules();
        assertEquals(layers.size(), 2);
        var rules = layers.get(1).getAllStyleRules();
        assertEquals(
                rules.stream()
                        .map(rule -> Objects.requireNonNull(rule.getDeclarationOfPropertyName("color"))
                                .getExpression()
                                .getAsCSSString(new CSSWriterSettings(true), 0))
                        .toList(),
                List.of("black", "red", "blue"));
        var alternate = Bundle.assemble(List.of(input), List.of(), List.of("Other"), "app.css");
        assertTrue(alternate.css().contains("color:green"));
        assertFalse(alternate.css().contains("color:blue"));
        assertFalse(alternate.css().contains("color:red"));
        assertEquals(
                Bundle.assemble(List.of(input), List.of(), List.of("Empty"), "app.css")
                        .css(),
                "@layer shared,utilities,components;\n");
        for (var owner : List.of("Missing", "../Base")) {
            var error = expectThrows(
                    IllegalArgumentException.class,
                    () -> Bundle.assemble(List.of(input), List.of(), List.of(owner), "app.css"));
            assertTrue(String.valueOf(error.getMessage()).contains("Global CSS root"));
        }
        resource(input, "Component", CssResource.Kind.COMPONENT, ".component{color:white;}", "Theme");
        resource(input, "Animation", CssResource.Kind.KEYFRAMES, "@keyframes a{}");
        for (var owner : List.of("Component", "Animation")) {
            expectThrows(
                    IllegalArgumentException.class,
                    () -> Bundle.assemble(List.of(input), List.of(), List.of(owner), "app.css"));
        }
        var implicit = Bundle.assemble(List.of(input), List.of(), List.of(), "app.css");
        assertTrue(implicit.css().contains("color:red"));
        assertTrue(implicit.css().contains("color:blue"));
        assertFalse(implicit.css().contains("color:green"));
        resource(input, "Base", CssResource.Kind.GLOBAL, "body{color:red;}", "Theme");
        var cycle = expectThrows(
                IllegalArgumentException.class,
                () -> Bundle.assemble(List.of(input), List.of(), List.of("Theme"), "app.css"));
        assertTrue(String.valueOf(cycle.getMessage()).contains("Theme -> Base -> Theme"));
    }

    @Test
    public void peerCyclesAndMixedRetentionPathsDoNotDefineGlobalCascadeOrder() throws Exception {
        Path input = tree("peers");
        resource(input, "A", CssResource.Kind.COMPONENT, ".a+.b{color:red;}", "B", "Theme");
        resource(input, "B", CssResource.Kind.COMPONENT, ".b+.a{color:blue;}", "A", "Other");
        resource(input, "Base", CssResource.Kind.GLOBAL, "body{color:black;}");
        resource(input, "Theme", CssResource.Kind.GLOBAL, "body{color:red;}", "Base", "B");
        resource(input, "Other", CssResource.Kind.GLOBAL, "body{color:blue;}", "Base", "A");
        resource(input, "Unused", CssResource.Kind.GLOBAL, "body{color:pink;}", "Missing");
        var result = Bundle.assemble(List.of(input), List.of(), List.of("Other"), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        var globals = sheet.getAllLayerRules().get(1).getAllStyleRules();
        assertEquals(
                globals.stream()
                        .map(r -> Objects.requireNonNull(r.getDeclarationOfPropertyName("color"))
                                .getExpression()
                                .getAsCSSString(new CSSWriterSettings(true), 0))
                        .toList(),
                List.of("black", "blue", "red"));
        var peers = sheet.getAllLayerRules().get(2).getAllStyleRules();
        assertEquals(
                peers.stream()
                        .map(r -> r.getSelectorsAsCSSString(new CSSWriterSettings(true), 0))
                        .toList(),
                List.of(".a+.b", ".b+.a"));
        assertEquals(
                JsonParser.parseString(result.map())
                        .getAsJsonObject()
                        .getAsJsonArray("sections")
                        .size(),
                5);
        assertFalse(result.css().contains("pink"));
        assertEquals(
                result,
                Bundle.assemble(List.of(input, input), List.of(), List.of("Other", "Base", "Other"), "app.css"));
        resource(input, "Base", CssResource.Kind.GLOBAL, "body{color:black;}", "Theme");
        var cycle = expectThrows(
                IllegalArgumentException.class,
                () -> Bundle.assemble(List.of(input), List.of(), List.of("Other"), "app.css"));
        assertTrue(String.valueOf(cycle.getMessage()).contains("Base -> Theme -> Base"), cycle.getMessage());
    }

    @Test
    public void selfPeerReferencesAndGlobalDiamondsEmitOnce() throws Exception {
        Path input = tree("self");
        resource(input, "A", CssResource.Kind.COMPONENT, ".a+.a{color:red;}", "A", "Theme");
        resource(input, "Base", CssResource.Kind.GLOBAL, "body{color:black;}");
        resource(input, "Left", CssResource.Kind.GLOBAL, "body{color:red;}", "Base");
        resource(input, "Right", CssResource.Kind.GLOBAL, "body{color:blue;}", "Base");
        resource(input, "Theme", CssResource.Kind.GLOBAL, "body{color:green;}", "Right", "Left");
        var result = Bundle.assemble(List.of(input), List.of(), List.of(), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        assertEquals(
                sheet.getAllLayerRules().get(1).getAllStyleRules().stream()
                        .map(r -> Objects.requireNonNull(r.getDeclarationOfPropertyName("color"))
                                .getExpression()
                                .getAsCSSString(new CSSWriterSettings(true), 0))
                        .toList(),
                List.of("black", "blue", "red", "green"));
        assertEquals(sheet.getAllLayerRules().get(2).getRuleCount(), 1);
    }

    @Test
    public void globalRootsKeepReferencedKeyframesAndCommandLineSelection() throws Exception {
        Path input = tree("global-animation");
        resource(input, "demo.Pulse", CssResource.Kind.KEYFRAMES, "@keyframes pulse{to{opacity:0;}}");
        resource(input, "demo.Outer$Defaults", CssResource.Kind.GLOBAL, "body{animation:pulse 1s;}", "demo.Pulse");
        var result = Bundle.assemble(List.of(input), List.of(), List.of("demo.Outer$Defaults"), "app.css");
        var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(result.css(), new CSSReaderSettings()));
        assertEquals(sheet.getAllLayerRules().size(), 3);
        assertEquals(sheet.getAllLayerRules().get(1).getAllStyleRules().size(), 1);
        assertEquals(sheet.getAllLayerRules().get(2).getAllRules().size(), 1);
        Path css = dir().resolve("selected.css");
        Path map = dir().resolve("selected.map");
        Bundle.run(List.of(
                "--input",
                input.toString(),
                "--global",
                "demo.Outer$Defaults",
                "--css",
                css.toString(),
                "--map",
                map.toString()));
        assertTrue(Files.readString(css).contains("@keyframes pulse"));
        assertTrue(Files.readString(css).contains("animation:pulse"));
        var consumer = new SourceMapConsumerV3();
        consumer.parse(Files.readString(map));
        int index = result.css().indexOf("body{");
        int line = (int) result.css()
                        .substring(0, index)
                        .chars()
                        .filter(c -> '\n' == c)
                        .count()
                + 1;
        assertEquals(
                Objects.requireNonNull(consumer.getMappingForLine(line, 1)).getOriginalFile(),
                "demo/Outer$Defaults.java");
    }
}
