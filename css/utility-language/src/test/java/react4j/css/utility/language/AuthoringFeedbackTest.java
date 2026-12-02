package react4j.css.utility.language;

import static org.testng.Assert.*;

import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import react4j.css.internal.CssCatalogue;
import react4j.css.internal.CssNames;
import react4j.css.internal.CssUtilityBinding;
import react4j.css.internal.SourceMap;

public final class AuthoringFeedbackTest {
    private static final String RULES = """
        @utility-rules;
        @scale spacing .25rem;
        @tokens space <length> { compact:1rem; }
        @utility flex {display:flex;}
        @utility "pad-{v}" (v:tokens(space)|scale(spacing)|arbitrary(<length>) within [0,*]) {padding:param(v);}
        @variant hover {&:hover {@slot;}}
        """;

    private static UtilityLanguage.Checked checked() {
        return UtilityLanguage.bind(
                UtilityLanguage.prepare(new UtilityLanguage.Source("rules.css", RULES)),
                "demo.Rules",
                new UtilityLanguage.Bindings(Set.of()));
    }

    @Test
    public void diagnosesPayloadSpansAndSuggestsRulesWithoutChangingResults() {
        var library = checked();
        String candidate = "hover:pad-[1s]";
        var batch = UtilityLanguage.expand(
                library, List.of(candidate, "flxe", "hovr:flex", "pad-missing", "pad-[-1px]", "flex"));
        assertEquals(batch.expansions().size(), 1);
        assertEquals(batch.diagnostics().size(), 5);
        var type = batch.diagnostics().get(0);
        assertEquals(type.code(), "U_VALUE_TYPE");
        assertEquals(type.origin().start(), candidate.indexOf('[') + 1);
        assertEquals(type.origin().end(), candidate.lastIndexOf(']'));
        assertEquals(type.facts().get("payload"), "1s");
        assertEquals(type.facts().get("expectedType"), "<length>");
        assertEquals(type.facts().get("requestOffset"), "6");
        assertEquals(type.related().get(0).start(), RULES.indexOf("@utility \"pad"));
        assertTrue(type.render().contains("Defined at rules.css:"));
        assertEquals(batch.diagnostics().get(1).facts().get("suggestions"), "flex");
        assertEquals(batch.diagnostics().get(2).facts().get("suggestions"), "hover");
        assertTrue(Objects.requireNonNull(batch.diagnostics().get(2).facts().get("suggestedTemplate"))
                .contains("&:hover"));
        assertEquals(batch.diagnostics().get(3).facts().get("allowedTokens"), "compact");
        assertEquals(batch.diagnostics().get(4).code(), "U_VALUE_RANGE");
        assertEquals(batch.diagnostics().get(4).related().get(0).start(), RULES.indexOf("@utility \"pad"));
    }

    @Test
    public void composedConditionsAndSelectorHooksKeepTheirOwnPayloadOffsets() {
        var library = UtilityLanguage.bind(
                UtilityLanguage.prepare(new UtilityLanguage.Source(
                        "rules.css",
                        RULES + "@variant \"cq-{v}\" (v:arbitrary(<length>)) {@container (width>param(v)) {@slot;}}")),
                "demo.Rules",
                new UtilityLanguage.Bindings(Set.of()));
        for (String candidate : List.of("hover:[&_.unknown]:flex", "cq-[anchor-size(width)]:flex")) {
            var error = UtilityLanguage.expand(library, List.of(candidate))
                    .diagnostics()
                    .get(0);
            assertEquals(error.origin().start(), candidate.indexOf('[') + 1);
            assertEquals(error.origin().end(), candidate.indexOf(']'));
        }
    }

    @Test
    public void descriptionsAndTracesExposeSourcesTokensConditionsAndDeferredChecks() {
        var library = checked();
        assertEquals(library.prepared().scales().get("spacing"), ".25rem");
        assertEquals(library.prepared().tokens().get(0).values().get("compact"), "1rem");
        assertEquals(
                Objects.requireNonNull(
                                library.prepared().tokens().get(0).origins().get("compact"))
                        .start(),
                RULES.indexOf("compact:"));
        assertTrue(library.prepared().variants().get(0).template().contains("@slot"));
        var expansion = UtilityLanguage.expand(library, List.of("hover:pad-compact"))
                .expansions()
                .get(0);
        assertEquals(expansion.trace().stream().map(UtilityLanguage.Trace::rule).toList(), List.of("hover", "pad-{v}"));
        assertEquals(expansion.trace().get(1).related().get(0).start(), RULES.indexOf("compact:"));
        var deferred = UtilityLanguage.expand(library, List.of("pad-[var(--absent)]"));
        assertEquals(deferred.diagnostics().get(0).code(), "U_EXTERNAL_PROPERTY");
        expectThrows(
                UnsupportedOperationException.class,
                () -> library.prepared().scales().clear());
    }

    @Test
    public void mappedDefinitionsAndLiteralContextErrorsUseTheirOriginalJavaFile() {
        String text = RULES + "@utility bad {padding:anchor(left);}";
        String original = "class Rules {\n" + text + "\n}";
        var failure = expectThrows(
                UtilityLanguage.Failure.class, () -> UtilityLanguage.prepare(mappedSource(text, original)));
        assertEquals(failure.diagnostic().code(), "U_VALUE_CONTEXT");
        assertEquals(failure.diagnostic().origin().source(), "Rules.java");
        assertEquals(failure.diagnostic().origin().start(), original.indexOf("padding:anchor"));
    }

    @Test
    public void unusedTokenContextsAndDuplicateDefinitionsPointToTokenEntries() {
        String context = "@utility-rules; @tokens sizes <length> { bad:anchor-size(width); } @utility \"p-{v}\""
                + " (v:tokens(sizes)) {padding:param(v);}";
        var bad = expectThrows(
                UtilityLanguage.Failure.class,
                () -> UtilityLanguage.prepare(new UtilityLanguage.Source("tokens.css", context)));
        assertEquals(bad.diagnostic().code(), "U_VALUE_CONTEXT");
        assertEquals(bad.diagnostic().origin().start(), context.indexOf("bad:"));
        String duplicate = "@utility-rules; @tokens sizes <length> { a:1px; a:2px; }";
        var overlap = expectThrows(
                UtilityLanguage.Failure.class,
                () -> UtilityLanguage.prepare(new UtilityLanguage.Source("tokens.css", duplicate)));
        assertEquals(overlap.diagnostic().origin().start(), duplicate.indexOf("a:2px"));
        assertEquals(overlap.diagnostic().related().get(0).start(), duplicate.indexOf("a:1px"));
    }

    @Test
    public void stableNativeSymbolsKeepTheirReadableNamesThroughCompression() {
        var prepared = UtilityLanguage.prepare(
                new UtilityLanguage.Source("rules.css", RULES + "@utility setup {--p:1;anchor-name:--trigger;}"));
        var library = UtilityLanguage.bind(
                prepared,
                "demo.Stable",
                new UtilityLanguage.Bindings(
                        Set.of(),
                        CssUtilityBinding.Context.empty(),
                        Set.of(),
                        Set.of(),
                        new UtilityLanguage.Stability(true, Set.of())));
        var expansion = UtilityLanguage.expand(UtilityLanguage.readChecked(library.json()), List.of("flex"))
                .expansions()
                .get(0);
        var catalogue = new CssCatalogue(
                Map.of(
                        library.owner(),
                        new CssCatalogue.Resource(
                                expansion.metadata(),
                                expansion.css(),
                                JsonParser.parseString(expansion.sourceMap()).getAsJsonObject())),
                "1".repeat(64),
                Map.of());
        var names = CssNames.create(catalogue, new CssNames.Policy(true, "app-"));
        assertTrue(names.entries().stream()
                .allMatch(entry -> entry.stable() && entry.readable().equals(entry.compiled())));
        assertTrue(
                names.entries().stream().anyMatch(entry -> entry.symbol().name().equals("--trigger")));
    }

    @Test
    public void descriptorFieldShapesAndInvalidSnapshotsHaveClearFailures() {
        var library = checked();
        for (String field : List.of(
                "owner",
                "kind",
                "source",
                "text",
                "sourceMap",
                "externalClasses",
                "exportedIds",
                "exportedAnimations",
                "bindings",
                "stability")) {
            var value = JsonParser.parseString(library.json()).getAsJsonObject();
            value.remove(field);
            assertTrue(String.valueOf(expectThrows(
                                    IllegalArgumentException.class, () -> UtilityLanguage.readChecked(value.toString()))
                            .getMessage())
                    .contains("descriptor"));
        }
        for (String field : List.of("imports", "properties", "ids", "assets", "fonts")) {
            var value = JsonParser.parseString(library.json()).getAsJsonObject();
            value.getAsJsonObject("bindings").addProperty(field, "wrong");
            assertTrue(String.valueOf(expectThrows(
                                    IllegalArgumentException.class, () -> UtilityLanguage.readChecked(value.toString()))
                            .getMessage())
                    .contains(field));
        }
        var wrongKind = JsonParser.parseString(library.json()).getAsJsonObject();
        wrongKind.addProperty("kind", "prepared");
        expectThrows(IllegalArgumentException.class, () -> UtilityLanguage.readChecked(wrongKind.toString()));
        var badSource = JsonParser.parseString(library.prepared().json()).getAsJsonObject();
        badSource.addProperty("text", "@utility-rules; @utility x;");
        assertTrue(String.valueOf(expectThrows(
                                IllegalArgumentException.class,
                                () -> UtilityLanguage.readPrepared(badSource.toString()))
                        .getMessage())
                .contains("model differs from its source"));
        for (String field : List.of("model", "sourceDigest")) {
            var value = JsonParser.parseString(library.prepared().json()).getAsJsonObject();
            value.remove(field);
            assertTrue(String.valueOf(expectThrows(
                                    IllegalArgumentException.class,
                                    () -> UtilityLanguage.readPrepared(value.toString()))
                            .getMessage())
                    .contains("descriptor"));
        }
        for (String field : List.of("scales", "tokens", "utilities", "variants", "support")) {
            var value = JsonParser.parseString(library.prepared().json()).getAsJsonObject();
            value.getAsJsonObject("model").remove(field);
            assertTrue(String.valueOf(expectThrows(
                                    IllegalArgumentException.class,
                                    () -> UtilityLanguage.readPrepared(value.toString()))
                            .getMessage())
                    .contains("descriptor"));
        }
        var badChecked = JsonParser.parseString(library.json()).getAsJsonObject();
        badChecked.addProperty("text", "@utility-rules; @utility x;");
        expectThrows(UtilityLanguage.Failure.class, () -> UtilityLanguage.readChecked(badChecked.toString()));
        expectThrows(
                IllegalArgumentException.class,
                () -> UtilityLanguage.bind(library.prepared(), " ", new UtilityLanguage.Bindings(Set.of())));
    }

    @Test
    public void malformedDescriptorsFailWithAnExplicitDescriptorError() {
        var checked = checked();
        for (String invalid : List.of("null", "[]", "{}", "{", "{\"version\":0}")) {
            var failure = expectThrows(IllegalArgumentException.class, () -> UtilityLanguage.readChecked(invalid));
            assertTrue(String.valueOf(failure.getMessage()).contains("descriptor"), failure.getMessage());
        }
        var value = JsonParser.parseString(checked.json()).getAsJsonObject();
        value.remove("sourceMap");
        assertTrue(String.valueOf(expectThrows(
                                IllegalArgumentException.class, () -> UtilityLanguage.readChecked(value.toString()))
                        .getMessage())
                .contains("sourceMap"));
        var bindings = JsonParser.parseString(checked.json()).getAsJsonObject();
        bindings.getAsJsonObject("bindings").remove("externalAnchors");
        assertTrue(String.valueOf(expectThrows(
                                IllegalArgumentException.class, () -> UtilityLanguage.readChecked(bindings.toString()))
                        .getMessage())
                .contains("externalAnchors"));
    }

    @Test(timeOut = 30_000)
    public void checkedProvidersKeepIndependentConcurrentExpansions() throws Exception {
        var libraries = List.of(
                checked(),
                UtilityLanguage.bind(
                        UtilityLanguage.prepare(
                                new UtilityLanguage.Source("rules.css", RULES.replace(".25rem", ".5rem"))),
                        "demo.Rules",
                        new UtilityLanguage.Bindings(Set.of())));
        var requests = List.of(List.of("pad-4", "hover:flex", "missing"), List.of("pad-2", "pad-[1s]"));
        var expected = libraries.stream()
                .map(library -> requests.stream()
                        .map(candidates -> UtilityLanguage.expand(library, candidates))
                        .toList())
                .toList();
        var descriptors = libraries.stream().map(UtilityLanguage.Checked::json).toList();
        var tasks = new ArrayList<Callable<UtilityLanguage.Batch>>();
        var startTogether = new CyclicBarrier(4);
        for (int i = 0; i < 16; i++) {
            var library = libraries.get(i % 2);
            var candidates = requests.get(i / 2 % 2);
            tasks.add(() -> {
                startTogether.await();
                return UtilityLanguage.expand(library, candidates);
            });
        }
        try (var executor = Executors.newFixedThreadPool(4)) {
            var results = executor.invokeAll(tasks);
            for (int i = 0; i < results.size(); i++) {
                assertEquals(results.get(i).get(), expected.get(i % 2).get(i / 2 % 2));
            }
        }
        assertEquals(libraries.stream().map(UtilityLanguage.Checked::json).toList(), descriptors);
    }

    @DataProvider
    public Object[][] compiledProviders() {
        return new Object[][] {{false}, {true}};
    }

    @Test(timeOut = 30_000, dataProvider = "compiledProviders")
    public void candidateAssignmentsCheckUnrequestedConsumersWithoutChangingTheProvider(boolean compiled)
            throws Exception {
        String animation = "@keyframes pulse {to{opacity:1;}} @utility run {animation-name:var(--value);}";
        String font =
                "@font-face {font-family:Widget;src:local('Widget');}" + " @utility use {font-family:var(--value);}";
        String data = "@utility data {content:var(--value);}";
        var definitions = List.of(
                animation,
                animation + data,
                font,
                font + data,
                font + "@property --value {syntax:\"Widget | <string>\";inherits:false;}");
        var failures = List.of(
                List.of("", "Unknown animation: Widget", "Unknown animation: other"),
                List.of("Ambiguous managed name", "Unknown animation: Widget", "Unknown animation: other"),
                List.of("", "", ""),
                List.of("", "Ambiguous managed name", ""),
                List.of("", "A registered name carrier cannot constrain a managed name", ""));
        var requests = List.of("set-['pulse']", "set-['Widget']", "set-['other']");
        for (int definition = 0; definition < definitions.size(); definition++) {
            var library = UtilityLanguage.bind(
                    UtilityLanguage.prepare(new UtilityLanguage.Source(
                            "carriers.css",
                            "@utility-rules;"
                                    + definitions.get(definition)
                                    + "@utility \"set-{v}\" (v:arbitrary(<string>)) {--value:param(v);}")),
                    "demo.Carriers",
                    new UtilityLanguage.Bindings(Set.of()));
            if (compiled) {
                library = UtilityLanguage.readCompiled(
                        library.prepared(), library.owner(), library.bindings(), true, library.compiledJson());
            }
            var active = library;
            String descriptor = library.json();
            var expected = new ArrayList<UtilityLanguage.Batch>();
            for (int request = 0; request < requests.size(); request++) {
                var batch = UtilityLanguage.expand(library, List.of(requests.get(request)));
                String failure = failures.get(definition).get(request);
                if (failure.isEmpty()) {
                    assertEquals(batch.diagnostics(), List.of());
                    String value = 0 == definition
                            ? "jcss-demo-Carriers--keyframes-pulse"
                            : 2 == definition && 1 == request
                                    ? "jcss-demo-Carriers--font-widget"
                                    : List.of("pulse", "Widget", "other").get(request);
                    assertTrue(batch.expansions().get(0).css().contains("--jcss-demo-Carriers--value:'" + value + "'"));
                } else {
                    assertEquals(batch.expansions(), List.of());
                    assertEquals(batch.diagnostics().get(0).code(), "U_BINDING");
                    assertTrue(batch.diagnostics().get(0).message().startsWith(failure));
                }
                expected.add(batch);
            }
            var tasks = new ArrayList<Callable<UtilityLanguage.Batch>>();
            var startTogether = new CyclicBarrier(4);
            for (int i = 0; i < 24; i++) {
                String candidate = requests.get(i % requests.size());
                tasks.add(() -> {
                    startTogether.await();
                    return UtilityLanguage.expand(active, List.of(candidate));
                });
            }
            try (var executor = Executors.newFixedThreadPool(4)) {
                var results = executor.invokeAll(tasks);
                for (int i = 0; i < results.size(); i++) {
                    assertEquals(results.get(i).get(), expected.get(i % requests.size()));
                }
            }
            assertEquals(library.json(), descriptor);
        }
    }

    @Test(timeOut = 30_000)
    public void mappedSourcesWithTheSameNameKeepIndependentConcurrentLocations() throws Exception {
        String text = RULES + "@utility bad {padding:anchor(left);}";
        var sources = new ArrayList<UtilityLanguage.Source>();
        var starts = new ArrayList<Integer>();
        for (int i = 0; i < 16; i++) {
            String original = "\n".repeat(i) + "class Rules {\n" + text + "\n}";
            sources.add(mappedSource(text, original));
            starts.add(original.indexOf("padding:anchor"));
        }
        var tasks = new ArrayList<Callable<UtilityLanguage.Diagnostic>>();
        var startTogether = new CyclicBarrier(4);
        for (int i = 0; i < 64; i++) {
            var source = sources.get(i / 2 % sources.size());
            tasks.add(() -> {
                startTogether.await();
                return expectThrows(UtilityLanguage.Failure.class, () -> UtilityLanguage.prepare(source))
                        .diagnostic();
            });
        }
        try (var executor = Executors.newFixedThreadPool(4)) {
            var results = executor.invokeAll(tasks);
            for (int i = 0; i < results.size(); i++) {
                var diagnostic = results.get(i).get();
                assertEquals(diagnostic.code(), "U_VALUE_CONTEXT");
                int source = i / 2 % sources.size();
                int offset = starts.get(source);
                assertEquals(
                        diagnostic.origin(),
                        new UtilityLanguage.Origin("Rules.java", offset, offset + 1, source + 7, 14));
            }
        }
    }

    @Test
    public void preparedModelsPreserveCompleteAuthoredSources() {
        String original = "// 😀 source\nclass Rules {\n" + RULES + "\n}";
        var prepared = UtilityLanguage.prepare(mappedSource(RULES, original));
        var restored = UtilityLanguage.readPrepared(prepared.json());
        var bindings = new UtilityLanguage.Bindings(Set.of());
        var candidates = List.of("pad-4", "hover:flex", "missing");
        var expected = UtilityLanguage.expand(UtilityLanguage.bind(prepared, "demo.Rules", bindings), candidates);
        var actual = UtilityLanguage.expand(UtilityLanguage.bind(restored, "demo.Rules", bindings), candidates);
        assertEquals(actual, expected);
        var map = JsonParser.parseString(actual.expansions().get(0).sourceMap()).getAsJsonObject();
        assertEquals(map.getAsJsonArray("sources").get(0).getAsString(), "Rules.java");
        assertEquals(map.getAsJsonArray("sourcesContent").get(0).getAsString(), original);
    }

    @Test
    public void unmappedSegmentsKeepTheirSourceLocationAfterRepeatedPreparation() {
        String bad = "@utility bad {padding:anchor(left);}";
        var writer = new SourceMap.Writer();
        writer.append(RULES, new SourceMap.Location("Rules.java", RULES, 0, 0));
        writer.append(bad);
        String text = writer.css();
        var source = new UtilityLanguage.Source("rules.css", text, writer.map("rules.css"));
        int offset = text.indexOf("padding:anchor");
        for (int i = 0; i < 2; i++) {
            var diagnostic = expectThrows(UtilityLanguage.Failure.class, () -> UtilityLanguage.prepare(source))
                    .diagnostic();
            assertEquals(diagnostic.code(), "U_VALUE_CONTEXT");
            assertEquals(diagnostic.origin(), new UtilityLanguage.Origin("rules.css", offset, offset + 1, 6, 14));
        }
    }

    private static UtilityLanguage.Source mappedSource(String text, String original) {
        var writer = new SourceMap.Writer();
        int base = original.indexOf(text);
        for (int i = 0; i < text.length(); i++) {
            int at = base + i;
            var line = (int)
                    original.substring(0, at).chars().filter(c -> '\n' == c).count();
            int column = at - original.lastIndexOf('\n', at - 1) - 1;
            writer.append(text.substring(i, i + 1), new SourceMap.Location("Rules.java", original, line, column));
        }
        return new UtilityLanguage.Source("rules.css", text, writer.map("rules.css"));
    }
}
