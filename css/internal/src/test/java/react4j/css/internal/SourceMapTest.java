package react4j.css.internal;

import static org.testng.Assert.*;

import com.google.debugging.sourcemap.SourceMapConsumerV3;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.jspecify.annotations.Nullable;
import org.testng.annotations.Test;

public final class SourceMapTest {
    @Test
    public void concurrentEncodingKeepsContentNamesAndPositionsIndependent() throws Exception {
        String suffix = " quote\" slash\\\n\r\t <>& é😀\n" + "line\n".repeat(12);
        var tasks = new ArrayList<Callable<@Nullable Void>>();
        for (int i = 0; i < 12; i++) {
            int index = i;
            tasks.add(() -> {
                String content = (0 == index % 2 ? "Aa" : "BB") + suffix;
                String source = 0 == index % 3 ? "same.java" : "other.java";
                for (int repeat = 0; repeat < 3; repeat++) {
                    String result = new SourceMap.Writer()
                            .append("x", new SourceMap.Location(source, content, index, 3))
                            .map("result\".css");
                    var json = JsonParser.parseString(result).getAsJsonObject();
                    assertEquals(result, json + "\n");
                    assertEquals(json.get("file").getAsString(), "result\".css");
                    assertEquals(json.getAsJsonArray("sources").get(0).getAsString(), source);
                    assertEquals(json.getAsJsonArray("sourcesContent").get(0).getAsString(), content);
                    var consumer = new SourceMapConsumerV3();
                    consumer.parse(result);
                    var origin = Objects.requireNonNull(consumer.getMappingForLine(1, 1));
                    assertEquals(origin.getOriginalFile(), source);
                    assertEquals(origin.getLineNumber(), index + 1);
                    assertEquals(origin.getColumnPosition(), 4);
                }
                return null;
            });
        }
        try (var executor = Executors.newFixedThreadPool(4)) {
            for (var result : executor.invokeAll(tasks)) {
                result.get();
            }
        }
    }

    @Test
    public void decodedLookupsUseTheLastAnchorAtAnOffset() {
        var map = JsonParser.parseString("""
            {"sources":["input.css"],"sourcesContent":["abc"],"mappings":"AAAA,AAAC,C,CAAD"}
            """).getAsJsonObject();
        var lookup = new SourceMap.Lookup("abc", map);
        assertEquals(lookup.location(0), new SourceMap.Location("input.css", "abc", 0, 1));
        assertNull(lookup.location(1));
        assertEquals(lookup.location(2), new SourceMap.Location("input.css", "abc", 0, 0));
        assertEquals(lookup.location(3), lookup.location(2));
    }

    @Test
    public void decodedLookupsKeepMappedUnmappedAndTerminalAnchors() {
        var first = new SourceMap.Location("A.java", "first", 2, 3);
        var second = new SourceMap.Location("B.java", "second", 0, 1);
        var writer = new SourceMap.Writer()
                .append(" ")
                .append("😀\r\n", first)
                .append("x", second)
                .append(" ");
        var map = JsonParser.parseString(writer.map("input.css")).getAsJsonObject();
        var lookup = new SourceMap.Lookup(writer.css(), map);
        map.addProperty("mappings", "");
        assertNull(lookup.location(0));
        assertEquals(lookup.location(1), first);
        assertEquals(lookup.location(2), first);
        assertEquals(lookup.location(5), second);
        assertNull(lookup.location(6));
        assertNull(lookup.location(writer.css().length()));
        expectThrows(IllegalArgumentException.class, () -> lookup.location(-1));
        expectThrows(
                IllegalArgumentException.class,
                () -> lookup.location(writer.css().length() + 1));
        assertNull(new SourceMap.Lookup("", map).location(0));
    }

    @Test
    public void closureReadsUtf16ColumnsUnmappedSpansAndSignedDeltas() throws Exception {
        var writer = new SourceMap.Writer();
        writer.append("", new SourceMap.Location("ignored", "", 0, 0));
        writer.append("é😀", new SourceMap.Location("A.java", "a\n😀", 20, 4096));
        writer.append(" ");
        writer.append("\n");
        writer.append("b", new SourceMap.Location("B.java", "b", 4, 100));
        writer.append("c", new SourceMap.Location("A.java", "a\n😀", 1, 2));
        writer.append("\n\n");
        writer.append("d", new SourceMap.Location("A.java", "a\n😀", 0, 0));
        String map = writer.map("output.css");
        var parsed = JsonParser.parseString(map).getAsJsonObject();
        assertEquals(parsed.get("file").getAsString(), "output.css");
        assertEquals(parsed.getAsJsonArray("sources").size(), 2);
        assertEquals(parsed.getAsJsonArray("sourcesContent").get(0).getAsString(), "a\n😀");
        var consumer = new SourceMapConsumerV3();
        consumer.parse(map);
        var first = consumer.getMappingForLine(1, 1);
        assertNotNull(first);
        assert null != first;
        assertEquals(first.getOriginalFile(), "A.java");
        assertEquals(first.getLineNumber(), 21);
        assertEquals(first.getColumnPosition(), 4097);
        assertNull(consumer.getMappingForLine(1, 4));
        var second = consumer.getMappingForLine(2, 1);
        assertNotNull(second);
        assert null != second;
        assertEquals(second.getOriginalFile(), "B.java");
        var reversed = consumer.getMappingForLine(2, 2);
        assertNotNull(reversed);
        assert null != reversed;
        assertEquals(reversed.getOriginalFile(), "A.java");
        assertEquals(reversed.getLineNumber(), 2);
        assertEquals(reversed.getColumnPosition(), 3);
        assertEquals(writer.css(), "é😀 \nbc\n\nd");
    }

    @Test
    public void rejectsAmbiguousSourcesAndInvalidLocations() {
        var writer = new SourceMap.Writer();
        writer.append("a", new SourceMap.Location("A.java", "a", 0, 0));
        expectThrows(
                IllegalArgumentException.class, () -> writer.append("b", new SourceMap.Location("A.java", "b", 0, 0)));
        expectThrows(
                IllegalArgumentException.class, () -> writer.append("b", new SourceMap.Location("B.java", "b", -1, 0)));
        expectThrows(
                IllegalArgumentException.class, () -> writer.append("b", new SourceMap.Location("B.java", "b", 0, -1)));
        assertEquals(SourceMap.reference("Button.css"), "\n/*# sourceMappingURL=Button.css.map */\n");
    }

    @Test
    public void projectionPreservesSignedLocationsAndUnmappedUtf16Spans() throws Exception {
        var writer = new SourceMap.Writer()
                .append("drop ")
                .append("é😀\n", new SourceMap.Location("A.java", "source A", 20, 4096))
                .append("b", new SourceMap.Location("B.java", "source B", 4, 100))
                .append("c", new SourceMap.Location("A.java", "source A", 1, 2))
                .append(" ");
        var map = JsonParser.parseString(writer.map("input.css")).getAsJsonObject();
        var projected = SourceMap.project(
                writer.css(), map, List.of(new SourceMap.Span(5, writer.css().length())));
        assertEquals(projected.css(), "é😀\nbc ");
        var consumer = new SourceMapConsumerV3();
        consumer.parse(projected.map("output.css"));
        var first = consumer.getMappingForLine(1, 1);
        assertNotNull(first);
        assert null != first;
        assertEquals(first.getLineNumber(), 21);
        assertEquals(first.getColumnPosition(), 4097);
        var reversed = consumer.getMappingForLine(2, 2);
        assertNotNull(reversed);
        assert null != reversed;
        assertEquals(reversed.getOriginalFile(), "A.java");
        assertEquals(reversed.getLineNumber(), 2);
        assertEquals(reversed.getColumnPosition(), 3);
        assertNull(consumer.getMappingForLine(2, 3));
        assertEquals(SourceMap.project(writer.css(), map, List.of()).css(), "");
        var emptyMap =
                JsonParser.parseString(new SourceMap.Writer().map("input.css")).getAsJsonObject();
        assertEquals(
                SourceMap.project("x", emptyMap, List.of(new SourceMap.Span(0, 1)))
                        .css(),
                "x");
    }

    @Test
    public void replacementAndPruningPreserveAnchorsAcrossCrLfTabsAndUtf16() throws Exception {
        String java = "class Styles {\r\n\t// 😀\r\n}\r\n";
        var before = new SourceMap.Location("Styles.java", java, 1, 1);
        var token = new SourceMap.Location("Styles.java", java, 2, 4);
        var after = new SourceMap.Location("Styles.java", java, 0, 0);
        var original = new SourceMap.Writer()
                .append("discard\r\n")
                .append("\t😀.", before)
                .append("longName", token)
                .append(" {\r\n", after)
                .append("  ")
                .append("color:red", after)
                .append(";}");
        var map = JsonParser.parseString(original.map("original.css")).getAsJsonObject();
        int start = original.css().indexOf("longName");
        for (String replacement : List.of("a", "muchLongerThanTheOriginalName")) {
            var renamed =
                    SourceMap.replace(original.css(), map, List.of(new SourceMap.Edit(start, start + 8, replacement)));
            var pruned = SourceMap.project(
                    renamed.css(),
                    JsonParser.parseString(renamed.map("renamed.css")).getAsJsonObject(),
                    List.of(new SourceMap.Span(9, renamed.css().length())));
            var consumer = new SourceMapConsumerV3();
            consumer.parse(pruned.map("final.css"));
            assertEquals(pruned.css(), "\t😀." + replacement + " {\r\n  color:red;}");
            assertEquals(
                    Objects.requireNonNull(consumer.getMappingForLine(1, 1)).getLineNumber(), 2);
            for (int col = 5; col < 5 + replacement.length(); col++) {
                var origin = consumer.getMappingForLine(1, col);
                assertNotNull(origin);
                assert null != origin;
                assertEquals(origin.getLineNumber(), 3);
                assertEquals(origin.getColumnPosition(), 5);
            }
            assertEquals(
                    Objects.requireNonNull(consumer.getMappingForLine(1, 5 + replacement.length()))
                            .getLineNumber(),
                    1);
            assertNull(consumer.getMappingForLine(2, 1));
            assertEquals(
                    Objects.requireNonNull(consumer.getMappingForLine(2, 3)).getLineNumber(), 1);
            assertEquals(
                    JsonParser.parseString(pruned.map("final.css"))
                            .getAsJsonObject()
                            .getAsJsonArray("sourcesContent")
                            .get(0)
                            .getAsString(),
                    java);
        }
    }

    @Test
    public void independentFragmentsComposeThroughPublishedInputOrigins() throws Exception {
        String java = "class Rules {\nfirst\n\t😀padding:param(v);\n}";
        var input = new SourceMap.Writer()
                .append("first\n", new SourceMap.Location("Rules.java", java, 1, 0))
                .append("\t😀", new SourceMap.Location("Rules.java", java, 2, 0))
                .append("padding:param(v);", new SourceMap.Location("Rules.java", java, 2, 3));
        var published = JsonParser.parseString(new SourceMap.Writer().map("provider.css"))
                .getAsJsonObject();
        SourceMap.addInput(
                published,
                "decoded.rules",
                input.css(),
                JsonParser.parseString(input.map("decoded.rules")).getAsJsonObject());
        var fragment = new SourceMap.Writer()
                .append("padding:137px", new SourceMap.Location("decoded.rules", input.css(), 1, 3))
                .append(";")
                .append("x", new SourceMap.Location("Other.css", "x", 0, 0));
        var map = JsonParser.parseString(fragment.map("fragment.css")).getAsJsonObject();
        var composed = new SourceMap.Writer().appendMapped(fragment.css(), map, published);
        var consumer = new SourceMapConsumerV3();
        consumer.parse(composed.map("final.css"));
        var origin = Objects.requireNonNull(consumer.getMappingForLine(1, 1));
        assertEquals(origin.getOriginalFile(), "Rules.java");
        assertEquals(origin.getLineNumber(), 3);
        assertEquals(origin.getColumnPosition(), 4);
        assertNull(consumer.getMappingForLine(1, 14));
        assertEquals(Objects.requireNonNull(consumer.getMappingForLine(1, 15)).getOriginalFile(), "Other.css");
        assertTrue(composed.map("final.css").contains("class Rules"));
        assertFalse(composed.map("final.css").contains("decoded.rules"));
        assertEquals(composed.css(), fragment.css());
        assertEquals(
                new SourceMap.Writer()
                        .appendMapped(fragment.css(), map, new JsonObject())
                        .map("final.css"),
                fragment.map("final.css"));
        var unknown = JsonParser.parseString(new SourceMap.Writer().map("unknown.css"))
                .getAsJsonObject();
        SourceMap.addInput(
                unknown,
                "decoded.rules",
                input.css(),
                JsonParser.parseString(new SourceMap.Writer().map("decoded.rules"))
                        .getAsJsonObject());
        var unmapped = new SourceMap.Writer().appendMapped(fragment.css(), map, unknown);
        consumer.parse(unmapped.map("unmapped.css"));
        assertNull(consumer.getMappingForLine(1, 1));
    }

    @Test
    public void inputCompositionRejectsStaleContentAndInvalidIntermediateCoordinates() {
        String input = "a\nb";
        var published = JsonParser.parseString(new SourceMap.Writer().map("provider.css"))
                .getAsJsonObject();
        SourceMap.addInput(
                published,
                "input",
                input,
                JsonParser.parseString(new SourceMap.Writer()
                                .append(input, new SourceMap.Location("Rules.java", input, 0, 0))
                                .map("input"))
                        .getAsJsonObject());
        for (var origin : List.of(
                new SourceMap.Location("input", input + "stale", 0, 0),
                new SourceMap.Location("input", input, 2, 0),
                new SourceMap.Location("input", input, 0, 2),
                new SourceMap.Location("input", input, 1, 2))) {
            var fragment = new SourceMap.Writer().append("x", origin);
            expectThrows(
                    IllegalArgumentException.class,
                    () -> new SourceMap.Writer()
                            .appendMapped(
                                    fragment.css(),
                                    JsonParser.parseString(fragment.map("fragment.css"))
                                            .getAsJsonObject(),
                                    published));
        }
        for (String invalid : List.of("AADA", "AAAD")) {
            var fragment = new SourceMap.Writer().append("x", new SourceMap.Location("input", input, 0, 0));
            var map = JsonParser.parseString(fragment.map("fragment.css")).getAsJsonObject();
            map.addProperty("mappings", invalid);
            expectThrows(
                    IllegalArgumentException.class, () -> new SourceMap.Writer().appendMapped("x", map, published));
        }
    }

    @Test
    public void projectionRejectsInvalidSpansAndMalformedVlqSegments() {
        var writer = new SourceMap.Writer().append("abc");
        var map = JsonParser.parseString(writer.map("input.css")).getAsJsonObject();
        expectThrows(IllegalArgumentException.class, () -> new SourceMap.Span(-1, 0));
        expectThrows(IllegalArgumentException.class, () -> new SourceMap.Span(2, 1));
        for (var spans : List.of(
                List.of(new SourceMap.Span(0, 4)), List.of(new SourceMap.Span(1, 2), new SourceMap.Span(0, 1)))) {
            expectThrows(IllegalArgumentException.class, () -> SourceMap.project(writer.css(), map, spans));
        }
        for (var encoded : List.of("!", "g", "ggggggggA", "AA")) {
            map.addProperty("mappings", encoded);
            expectThrows(
                    IllegalArgumentException.class,
                    () -> SourceMap.project(writer.css(), map, List.of(new SourceMap.Span(0, 3))));
        }
    }
}
