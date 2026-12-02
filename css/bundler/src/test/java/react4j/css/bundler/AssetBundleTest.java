package react4j.css.bundler;

import static org.testng.Assert.*;

import com.google.debugging.sourcemap.SourceMapConsumerV3;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.helger.css.reader.CSSReader;
import com.helger.css.reader.CSSReaderSettings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.testng.annotations.Test;
import react4j.css.internal.AssetResource;
import react4j.css.internal.CssCatalogue;
import react4j.css.internal.CssLink;
import react4j.css.internal.SourceMap;

public final class AssetBundleTest {
    private static Path input(boolean optimized, String kind) {
        return Path.of(Objects.requireNonNull(
                System.getProperty("asset." + (optimized ? "optimized" : "development") + "." + kind)));
    }

    private static List<String> args(Path directory, boolean optimized) throws IOException {
        return args(directory, optimized, input(optimized, "catalogue"));
    }

    private static List<String> args(Path directory, boolean optimized, Path catalogue) throws IOException {
        var options = new ArrayList<>(List.of(
                "--directory",
                directory.resolve("web").toString(),
                "--manifest",
                directory.resolve("manifest.json").toString(),
                "--output-js",
                directory.resolve("web/app.js").toString(),
                "--output-map",
                directory.resolve("web/app.js.map").toString(),
                "--javascript",
                input(optimized, "javascript").toString(),
                "--map",
                input(optimized, "map").toString(),
                "--link-config",
                input(optimized, "config").toString(),
                "--liveness",
                input(optimized, "report").toString(),
                "--link",
                "//css/integration-tests/src/test/js/react4j/css/integration:asset_"
                        + (optimized ? "optimized" : "development"),
                "--input",
                input(optimized, "tree").toString(),
                "--asset-catalogue",
                catalogue.toString()));
        int index = 0;
        for (var entry : AssetResource.catalogue(List.of(catalogue)).entrySet()) {
            var metadata = directory.resolve("prepared" + index++ + ".json");
            Files.writeString(
                    metadata,
                    AssetContent.prepare(entry.getKey(), Path.of(entry.getValue()))
                            .json()
                            .toString());
            options.addAll(List.of("--prepared", metadata.toString()));
        }
        return options;
    }

    private static List<String> change(List<String> args, String key, Path value) {
        var changed = new ArrayList<>(args);
        changed.set(changed.indexOf(key) + 1, value.toString());
        return changed;
    }

    @Test
    public void realClosureLinksProduceOnlyRequiredAssetsAndPreserveJavaOrigins() throws Exception {
        for (boolean optimized : List.of(false, true)) {
            var directory = Files.createTempDirectory("asset-bundle");
            try {
                AssetBundle.run(args(directory, optimized));
                var inventory = JsonParser.parseString(Files.readString(directory.resolve("manifest.json")))
                        .getAsJsonObject();
                var assets = inventory.getAsJsonArray("assets");
                assertEquals(assets.size(), optimized ? 1 : 2);
                assertEquals(inventory.getAsJsonArray("pruned").size(), optimized ? 1 : 0);
                var first = assets.get(0).getAsJsonObject();
                String url = first.get("url").getAsString();
                assertTrue(url.matches("assets/[A-Za-z0-9_-]{43}\\.svg"), url);
                assertEquals(
                        first.get("sha256").getAsString(),
                        CssLink.digest(directory.resolve("web").resolve(url)));
                assertEquals(first.get("mediaType").getAsString(), "image/svg+xml");
                assertEquals(
                        first.getAsJsonArray("accessors").get(0).getAsString(),
                        "react4j.css.integration.AssetFixtures$Media#icon");
                assertEquals(
                        first.getAsJsonArray("retainedBy").get(0).getAsString(),
                        "java:react4j.css.integration.AssetFixtures$Media#icon");
                String js = Files.readString(directory.resolve("web/app.js"));
                assertTrue(
                        js.contains("globalThis.document.currentScript.src"),
                        js.substring(0, Math.min(200, js.length())));
                assertFalse(js.contains("react4j-asset:"));
                // This authored string shares the asset's spelling but is not a generated accessor.
                assertEquals(js.split("asset:react4j/css/integration/asset.svg", -1).length - 1, 1);
                assertFalse(js.contains("asset:react4j/css/integration/unused.svg"));
                var map = JsonParser.parseString(Files.readString(directory.resolve("web/app.js.map")))
                        .getAsJsonObject();
                var consumer = new SourceMapConsumerV3();
                consumer.parse(map.toString());
                int index = js.indexOf(url);
                int line = (int) js.substring(0, index)
                                .chars()
                                .filter(c -> '\n' == c)
                                .count()
                        + 1;
                int column = index - js.lastIndexOf('\n', index - 1);
                var origin = Objects.requireNonNull(consumer.getMappingForLine(line, column));
                assertTrue(origin.getOriginalFile().endsWith("AssetFixtures_Assets_Media.java"), origin.toString());
                assertTrue(hasCompleteJava(
                        map,
                        Files.readString(input(optimized, "tree")
                                .resolve("react4j/css/integration/AssetFixtures_Assets_Media.java"))));
                var repeat = directory.resolve("again");
                Files.createDirectory(repeat);
                AssetBundle.run(args(repeat, optimized));
                assertEquals(Files.readString(repeat.resolve("manifest.json")), inventory + "\n");
                assertEquals(Files.readString(repeat.resolve("web/app.js")), js);
                assertEquals(Files.readString(repeat.resolve("web/app.js.map")), map + "\n");
                expectThrows(IllegalArgumentException.class, () -> AssetBundle.run(args(directory, optimized)));
            } finally {
                delete(directory);
            }
        }
    }

    private static boolean hasCompleteJava(JsonObject map, String expected) {
        if (map.has("sections")) {
            return map.getAsJsonArray("sections").asList().stream()
                    .anyMatch(
                            section -> hasCompleteJava(section.getAsJsonObject().getAsJsonObject("map"), expected));
        }
        for (int i = 0; i < map.getAsJsonArray("sources").size(); i++) {
            if (map.getAsJsonArray("sources").get(i).getAsString().endsWith("AssetFixtures_Assets_Media.java")) {
                return map.getAsJsonArray("sourcesContent").get(i).getAsString().equals(expected);
            }
        }
        return false;
    }

    @Test
    public void cssVariantsRetainOnlySurvivingFilesAndFamiliesAndKeepStylesheetRelativeUrls() throws Exception {
        for (boolean optimized : List.of(false, true)) {
            var directory = Files.createTempDirectory("asset-css");
            try {
                var style = new JsonObject();
                style.addProperty("input", input(optimized, "css").toString());
                style.addProperty("map", input(optimized, "cssmap").toString());
                style.addProperty("output", directory.resolve("final.css").toString());
                style.addProperty(
                        "outputMap", directory.resolve("final.css.map").toString());
                style.addProperty("name", "styles/app.css");
                var options = args(directory, optimized);
                options.addAll(List.of("--style", style.toString()));
                AssetBundle.run(options);
                String css = Files.readString(directory.resolve("final.css"));
                var sheet = Objects.requireNonNull(CSSReader.readFromStringReader(css, new CSSReaderSettings()));
                assertEquals(
                        sheet.getAllLayerRules().stream()
                                .mapToInt(layer -> layer.getFontFaceRuleCount())
                                .sum(),
                        optimized ? 2 : 3);
                assertFalse(css.contains("asset:"));
                assertTrue(css.contains("../assets/"), css);
                assertTrue(css.contains("?variant=1#shape"), css);
                var inventory = JsonParser.parseString(Files.readString(directory.resolve("manifest.json")))
                        .getAsJsonObject();
                assertEquals(inventory.getAsJsonArray("assets").size(), optimized ? 1 : 2);
                assertTrue(inventory.toString().contains("css:styles/app.css"));
                var map = JsonParser.parseString(Files.readString(directory.resolve("final.css.map")))
                        .getAsJsonObject();
                var consumer = new SourceMapConsumerV3();
                consumer.parse(map.toString());
                int index = css.indexOf("../assets/");
                int line = (int) css.substring(0, index)
                                .chars()
                                .filter(c -> '\n' == c)
                                .count()
                        + 1;
                int column = index - css.lastIndexOf('\n', index - 1);
                assertTrue(Objects.requireNonNull(consumer.getMappingForLine(line, column))
                        .getOriginalFile()
                        .endsWith("CssAssetStyles.java"));
                assertTrue(map.toString().contains("class CssAssetStyles"));
                if (optimized) {
                    var alternate = style.deepCopy();
                    alternate.addProperty("input", input(true, "alternate").toString());
                    alternate.addProperty("map", input(true, "alternatemap").toString());
                    alternate.addProperty(
                            "output", directory.resolve("alternate.css").toString());
                    alternate.addProperty(
                            "outputMap", directory.resolve("alternate.css.map").toString());
                    alternate.addProperty("name", "alternate.css");
                    var union = directory.resolve("union");
                    Files.createDirectory(union);
                    var combined = args(union, true);
                    combined.addAll(List.of("--style", style.toString(), "--style", alternate.toString()));
                    AssetBundle.run(combined);
                    var manifest = JsonParser.parseString(Files.readString(union.resolve("manifest.json")))
                            .getAsJsonObject();
                    assertEquals(manifest.getAsJsonArray("assets").size(), 2);
                    assertTrue(manifest.getAsJsonArray("pruned").isEmpty());
                    assertTrue(manifest.toString().contains("css:alternate.css"));
                    var cssOnly = manifest.getAsJsonArray("assets").asList().stream()
                            .map(value -> value.getAsJsonObject())
                            .filter(value ->
                                    value.get("logicalPath").getAsString().endsWith("unused.svg"))
                            .findFirst()
                            .orElseThrow();
                    assertEquals(
                            cssOnly.getAsJsonArray("accessors").get(0).getAsString(),
                            "react4j.css.integration.AssetFixtures$Media#unused");
                    assertEquals(cssOnly.getAsJsonArray("retainedBy").size(), 1);
                    assertEquals(cssOnly.getAsJsonArray("retainedBy").get(0).getAsString(), "css:alternate.css");
                    String alternateCss = Files.readString(directory.resolve("alternate.css"));
                    String relativeUrl = cssOnly.get("url").getAsString();
                    assertTrue(
                            alternateCss.contains("@supports (color:red){background:url(" + relativeUrl), alternateCss);
                    assertFalse(alternateCss.contains("../assets/"));
                    var alternateMap = new SourceMapConsumerV3();
                    alternateMap.parse(Files.readString(directory.resolve("alternate.css.map")));
                    int urlStart = alternateCss.indexOf(relativeUrl);
                    int urlLine = 1
                            + (int) alternateCss
                                    .substring(0, urlStart)
                                    .chars()
                                    .filter(c -> '\n' == c)
                                    .count();
                    int urlColumn = urlStart - alternateCss.lastIndexOf('\n', urlStart - 1);
                    var origin = Objects.requireNonNull(alternateMap.getMappingForLine(urlLine, urlColumn));
                    assertTrue(origin.getOriginalFile().endsWith("CssAssetStyles.java"), origin.toString());
                }
            } finally {
                delete(directory);
            }
        }
    }

    @Test
    public void identicalCompatibleFilesDeduplicateAndUsefulMediaTypesAreDeterministic() throws Exception {
        var directory = Files.createTempDirectory("asset-dedup");
        try {
            var first = directory.resolve("one.svg");
            var original = AssetResource.catalogue(List.of(input(false, "catalogue")));
            Files.copy(Path.of(original.values().iterator().next()), first);
            var second = directory.resolve("two.svg");
            Files.copy(first, second);
            var files = new JsonObject();
            files.addProperty("react4j/css/integration/asset.svg", first.toString());
            files.addProperty("react4j/css/integration/unused.svg", second.toString());
            var manifest = directory.resolve("files.json");
            Files.writeString(manifest, files.toString());
            AssetBundle.run(args(directory, false, manifest));
            var inventory = JsonParser.parseString(Files.readString(directory.resolve("manifest.json")))
                    .getAsJsonObject();
            assertEquals(inventory.getAsJsonArray("assets").size(), 2);
            assertEquals(
                    inventory.getAsJsonArray("assets").get(0).getAsJsonObject().get("url"),
                    inventory.getAsJsonArray("assets").get(1).getAsJsonObject().get("url"));
            try (var paths = Files.list(directory.resolve("web/assets"))) {
                assertEquals(paths.count(), 1L);
            }
        } finally {
            delete(directory);
        }
        assertEquals(AssetMedia.forPath("photo.JPEG"), new AssetMedia("jpg", "image/jpeg"));
        assertEquals(AssetMedia.forPath("data.map"), new AssetMedia("json", "application/json"));
        for (var extension : List.of(
                "svg", "png", "jpg", "gif", "webp", "avif", "ico", "woff", "woff2", "ttf", "otf", "css", "js", "json",
                "txt", "xml", "html", "wav", "mp3", "ogg", "wasm", "pdf")) {
            assertEquals(AssetMedia.forPath("file." + extension).extension(), extension);
            assertFalse(AssetMedia.forPath("file." + extension).type().isBlank());
        }
        assertEquals(AssetMedia.forPath("unknown"), new AssetMedia("bin", "application/octet-stream"));
    }

    @Test
    public void staleMissingAndMalformedEvidenceCannotProduceAnEmptyAssetSet() throws Exception {
        var directory = Files.createTempDirectory("asset-evidence");
        try {
            for (var invalid : List.of(
                    List.<String>of(),
                    List.of("--input"),
                    List.of("--unknown", "x"),
                    List.of("--link", "a", "--link", "b"))) {
                expectThrows(IllegalArgumentException.class, () -> AssetBundle.run(invalid));
            }
            var config = directory.resolve("config.json");
            Files.writeString(config, Files.readString(input(true, "config")).replace("\"link\":", "\"oldLink\":"));
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetBundle.run(change(args(directory, true), "--link-config", config)));
            var wrongLink = args(directory, true);
            wrongLink.set(wrongLink.indexOf("--link") + 1, "//:other");
            expectThrows(IllegalArgumentException.class, () -> AssetBundle.run(wrongLink));
            var report = directory.resolve("report.json");
            Files.writeString(report, "{}");
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetBundle.run(change(args(directory, true), "--liveness", report)));
            var catalogue = directory.resolve("files.json");
            Files.writeString(catalogue, "{}");
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetBundle.run(change(args(directory, true), "--asset-catalogue", catalogue)));
            var map = directory.resolve("empty.map");
            Files.writeString(map, "");
            expectThrows(
                    IllegalArgumentException.class, () -> AssetBundle.run(change(args(directory, true), "--map", map)));
        } finally {
            delete(directory);
        }
    }

    @Test
    public void bootstrapPreservesStrictDirectivesAndAvoidsEveryExistingIdentifier() throws Exception {
        var link = CssLink.read(Files.readString(input(true, "config")));
        var asset = link.assets().get(0);
        String code = "'use strict';\nvar $r4jAssetBase='authored';window.result=\"" + asset.token() + "\";";
        var map = JsonParser.parseString(new SourceMap.Writer()
                        .append(code, new SourceMap.Location("Binding.java", "complete java", 1, 0))
                        .map("app.js"))
                .getAsJsonObject();
        var result = AssetJavaScript.rewrite(code, map, link, Map.of(asset.token(), "assets/icon.svg"));
        assertTrue(result.text().indexOf("'use strict'") < result.text().indexOf("var $r4jAssetBase_"), result.text());
        assertTrue(result.text().contains("($r4jAssetBase_+\"assets/icon.svg\")"), result.text());
        assertTrue(result.text().contains("var $r4jAssetBase='authored'"), result.text());
        var empty = JsonParser.parseString(new SourceMap.Writer().map("app.js")).getAsJsonObject();
        expectThrows(IllegalArgumentException.class, () -> AssetJavaScript.rewrite("var x=;", empty, link, Map.of()));
        expectThrows(
                IllegalArgumentException.class,
                () -> AssetJavaScript.rewrite("window.result='react4j-asset:unknown';", empty, link, Map.of()));
        expectThrows(
                IllegalArgumentException.class,
                () -> AssetJavaScript.rewrite(
                        "window.result='ordinary';", empty, link, Map.of(asset.token(), "assets/icon.svg")));
        expectThrows(
                IllegalArgumentException.class,
                () -> AssetJavaScript.rewrite("window.result=1;", new JsonObject(), link, Map.of()));
    }

    @Test
    public void bootstrapStaysInsideAnImmediatelyInvokedOutputWrapper() throws Exception {
        var link = CssLink.read(Files.readString(input(true, "config")));
        var asset = link.assets().get(0);
        for (String wrapper : List.of(
                "(function(){%s})();",
                "(function(){%s}).call(globalThis);",
                "!function(){%s}();",
                "void function(){%s}();",
                "(function(){%s}).apply(globalThis,[]);",
                "(()=>{%s})();")) {
            String code = wrapper.formatted("'use strict';window.result=\"" + asset.token() + "\";");
            var map = JsonParser.parseString(new SourceMap.Writer()
                            .append(code, new SourceMap.Location("Binding.java", "complete java", 1, 0))
                            .map("app.js"))
                    .getAsJsonObject();
            var result = AssetJavaScript.rewrite(code, map, link, Map.of(asset.token(), "assets/icon.svg"));
            assertTrue(result.text().startsWith(code.substring(0, code.indexOf("window.result"))), result.text());
            assertTrue(
                    result.text().indexOf("'use strict'") < result.text().indexOf("var $r4jAssetBase"), result.text());
            assertTrue(
                    result.text().indexOf("var $r4jAssetBase") < result.text().indexOf("window.result"), result.text());
        }
        for (String code : List.of(
                "(function(value){window.result=value;})(\"" + asset.token() + "\");",
                "window.getAsset=function(){return \"" + asset.token() + "\";};",
                "(function(){window.result=\"" + asset.token() + "\";})();window.other=1;")) {
            var map =
                    JsonParser.parseString(new SourceMap.Writer().map("app.js")).getAsJsonObject();
            var result = AssetJavaScript.rewrite(code, map, link, Map.of(asset.token(), "assets/icon.svg"));
            assertTrue(result.text().startsWith("var $r4jAssetBase="), result.text());
        }
    }

    @Test
    public void finalizationUsesExactRangesBeyondTheCompilerColumnLimit() throws Exception {
        var link = CssLink.read(Files.readString(input(true, "config")));
        var asset = link.assets().get(0);
        for (String wrapper : List.of("%s", "/*" + "x".repeat(4100) + "*/(function(){'use strict';%s})();")) {
            String first = "\"" + asset.token() + "\"";
            String second = "\"\\u0072" + asset.token().substring(1) + "\"";
            String body = "var padding='" + "x".repeat(4100) + "';window.first=" + first
                    + ";/*'react4j-asset:comment'*/window.pattern=/react4j-asset:pattern/;window.second=" + second
                    + ";window.tail=1;";
            String code = wrapper.formatted(body);
            int start = code.indexOf(first);
            var map = JsonParser.parseString(new SourceMap.Writer()
                            .append(code.substring(0, start), new SourceMap.Location("Binding.java", code, 0, 0))
                            .append(first, new SourceMap.Location("Binding.java", code, 0, start))
                            .append(
                                    code.substring(start + first.length()),
                                    new SourceMap.Location("Binding.java", code, 0, start + first.length()))
                            .map("app.js"))
                    .getAsJsonObject();
            var result = AssetJavaScript.rewrite(code, map, link, Map.of(asset.token(), "assets/icon.svg"));
            String replacement = "($r4jAssetBase+\"assets/icon.svg\")";
            assertEquals(result.text().split(Pattern.quote(replacement), -1).length - 1, 2);
            assertTrue(result.text().contains("/*'react4j-asset:comment'*/window.pattern=/react4j-asset:pattern/;"));
            assertTrue(result.text().contains("window.tail=1;"));
            if (wrapper.contains("function")) {
                assertTrue(result.text().indexOf("'use strict'") < result.text().indexOf("var $r4jAssetBase="));
            }
            var consumer = new SourceMapConsumerV3();
            consumer.parse(result.map().toString());
            int at = result.text().indexOf(replacement);
            int line = (int) result.text()
                            .substring(0, at)
                            .chars()
                            .filter(c -> '\n' == c)
                            .count()
                    + 1;
            int column = at - result.text().lastIndexOf('\n', at - 1);
            var origin = Objects.requireNonNull(consumer.getMappingForLine(line, column));
            assertEquals(origin.getOriginalFile(), "Binding.java");
            assertEquals(origin.getColumnPosition(), start + 1);
        }
    }

    @Test
    public void repeatedCssFinalizationUsesCurrentMapsAndAssetUrls() throws Exception {
        var directory = Files.createTempDirectory("asset-css-current-map");
        try {
            var map = directory.resolve("input.css.map");
            var original = JsonParser.parseString(Files.readString(input(false, "cssmap")))
                    .getAsJsonObject();
            Files.writeString(map, original.toString());
            var output = directory.resolve("output.css");
            var outputMap = directory.resolve("output.css.map");
            var style = new AssetCss(input(false, "css"), map, output, outputMap, "css/example.css");
            var references = style.references();
            assertFalse(references.isEmpty());
            var urls = references.stream()
                    .collect(Collectors.toMap(
                            path -> path, path -> "assets/" + Path.of(path).getFileName()));
            style.write(urls);
            String first = Files.readString(output);
            var expected = JsonParser.parseString(Files.readString(outputMap)).getAsJsonObject();
            assertTrue(appendJavaComment(original) > 0);
            assertTrue(appendJavaComment(expected) > 0);
            Files.writeString(map, original.toString());
            assertEquals(style.references(), references);
            style.write(urls);
            assertEquals(Files.readString(output), first);
            assertEquals(JsonParser.parseString(Files.readString(outputMap)), expected);
            var changed = urls.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey, entry -> entry.getValue().replace("assets/", "current-assets/")));
            style.write(changed);
            assertTrue(Files.readString(output).contains("current-assets/"));
            assertNotEquals(Files.readString(output), first);
            assertEquals(style.references(), references);
        } finally {
            delete(directory);
        }
    }

    private static int appendJavaComment(JsonObject map) {
        if (map.has("sections")) {
            return map.getAsJsonArray("sections").asList().stream()
                    .mapToInt(section ->
                            appendJavaComment(section.getAsJsonObject().getAsJsonObject("map")))
                    .sum();
        }
        int count = 0;
        var sources = map.getAsJsonArray("sources");
        var contents = map.getAsJsonArray("sourcesContent");
        for (int i = 0; i < sources.size(); i++) {
            if (sources.get(i).getAsString().endsWith(".java")) {
                contents.set(
                        i,
                        new JsonPrimitive(contents.get(i).getAsString() + "\n// refreshed complete authored source\n"));
                count++;
            }
        }
        return count;
    }

    @Test
    public void developmentMapSectionsKeepUtf16OffsetsAcrossInputBoundaries() throws Exception {
        var directory = Files.createTempDirectory("asset-map-offsets");
        try {
            var link = CssLink.read(Files.readString(input(false, "config")));
            var first = input(false, "tree").resolve(link.assets().get(0).source());
            String code;
            try (var files = Files.walk(input(false, "tree"))) {
                var javascript = new StringBuilder(Files.readString(first));
                for (var file : files.filter(Files::isRegularFile)
                        .filter(file -> !file.equals(first))
                        .filter(file -> file.toString().endsWith(".js"))
                        .sorted()
                        .toList()) {
                    javascript.append(Files.readString(file));
                }
                code = javascript.toString();
            }
            var empty = directory.resolve("empty.map");
            Files.writeString(empty, "");
            var original = AssetJavaScript.mapping(code, empty, link, List.of(input(false, "tree")));
            var firstOffset =
                    original.getAsJsonArray("sections").get(0).getAsJsonObject().getAsJsonObject("offset");
            assertEquals(firstOffset.get("line").getAsInt(), 0);
            assertEquals(firstOffset.get("column").getAsInt(), 0);
            for (String prefix : List.of(
                    "",
                    "/*\uD83D\uDE00*/",
                    "/*\uD83D\uDE00*/\r\n/*x*/",
                    "\n\n",
                    "/*goog.module('decoy');goog.module(*/")) {
                var expected = original.deepCopy();
                var lines = (int) prefix.chars().filter(c -> '\n' == c).count();
                int columns = prefix.length() - prefix.lastIndexOf('\n') - 1;
                for (var section : expected.getAsJsonArray("sections")) {
                    var offset = section.getAsJsonObject().getAsJsonObject("offset");
                    int line = offset.get("line").getAsInt();
                    offset.addProperty("line", line + lines);
                    if (0 == line) {
                        offset.addProperty("column", offset.get("column").getAsInt() + columns);
                    }
                }
                assertEquals(
                        AssetJavaScript.mapping(prefix + code, empty, link, List.of(input(false, "tree"))), expected);
            }
        } finally {
            delete(directory);
        }
    }

    @Test
    public void developmentMapsRejectMissingAndDuplicatedBindingInputs() throws Exception {
        var directory = Files.createTempDirectory("asset-development-map");
        try {
            var link = CssLink.read(Files.readString(input(false, "config")));
            String code = Files.readString(input(false, "javascript"));
            var empty = directory.resolve("empty.map");
            Files.writeString(empty, "");
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetJavaScript.mapping(code, empty, link, List.of(directory)));
            var name = link.assets().get(0).source();
            var duplicate = directory.resolve(name);
            Files.createDirectories(Objects.requireNonNull(duplicate.getParent()));
            Files.copy(input(false, "tree").resolve(name), duplicate);
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetJavaScript.mapping(code, empty, link, List.of(directory, input(false, "tree"))));
            String original = Files.readString(duplicate);
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetJavaScript.mapping(code + original, empty, link, List.of(input(false, "tree"))));
            assertTrue(AssetJavaScript.mapping("", empty, link, List.of(input(false, "tree")))
                    .getAsJsonArray("sections")
                    .isEmpty());
        } finally {
            delete(directory);
        }
    }

    @Test
    public void developmentMapsRequireGeneratedModuleDeclarations() throws Exception {
        var directory = Files.createTempDirectory("asset-development-module");
        try {
            var tree = input(false, "tree");
            try (var paths = Files.walk(tree)) {
                for (var path : paths.toList()) {
                    var target = directory.resolve(tree.relativize(path));
                    if (Files.isDirectory(path)) {
                        Files.createDirectories(target);
                    } else {
                        Files.copy(path, target);
                    }
                }
            }
            var link = CssLink.read(Files.readString(input(false, "config")));
            var binding = directory.resolve(link.assets().get(0).source());
            String original = Files.readString(binding);
            Files.delete(binding);
            Files.writeString(binding, original.replace("goog.module(", "wrong.module("));
            var empty = directory.resolve("empty.map");
            Files.writeString(empty, "");
            var error = expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetJavaScript.mapping(
                            Files.readString(input(false, "javascript")), empty, link, List.of(directory)));
            assertTrue(String.valueOf(error.getMessage()).contains("no module declaration"), error.getMessage());
        } finally {
            delete(directory);
        }
    }

    @Test
    public void developmentFinalizationChecksTokensAndSupportsSuppliedAndEmptyMaps() throws Exception {
        var directory = Files.createTempDirectory("asset-development-finalize");
        try {
            var link = CssLink.read(Files.readString(input(false, "config")));
            String code = Files.readString(input(false, "javascript"));
            var urls = new TreeMap<String, String>();
            for (var asset : link.assets()) {
                urls.put(asset.binding().value(), "assets/" + asset.binding().method() + ".svg");
            }
            var empty = directory.resolve("empty.map");
            Files.writeString(empty, "");
            var supplied = directory.resolve("supplied.map");
            Files.writeString(
                    supplied,
                    AssetJavaScript.mapping(code, empty, link, List.of(input(false, "tree")))
                            .toString());
            for (var map : List.of(empty, supplied)) {
                var result = AssetJavaScript.finalizeBundle(code, map, link, List.of(input(false, "tree")), urls);
                assertTrue(result.text().contains("globalThis.document.currentScript.src"));
                assertTrue(result.text().endsWith("//# sourceMappingURL=app.js.map\n"));
                assertTrue(result.text().contains("assets/icon.svg"));
                assertEquals(result.map().get("file").getAsString(), "app.js");
            }
            expectThrows(
                    IllegalArgumentException.class,
                    () -> AssetJavaScript.finalizeBundle(
                            code + "\nwindow.bad='react4j-asset:unknown';",
                            empty,
                            link,
                            List.of(input(false, "tree")),
                            urls));
            var none = CssLink.create(CssCatalogue.read(List.of()), "empty", false);
            var result = AssetJavaScript.finalizeBundle("window.example=1;", empty, none, List.of(), Map.of());
            assertEquals(result.text(), "window.example=1;\n//# sourceMappingURL=app.js.map\n");
            assertTrue(result.map().getAsJsonArray("sections").isEmpty());
        } finally {
            delete(directory);
        }
    }

    @Test
    public void developmentFinalizationChecksEscapedReservedTokens() throws Exception {
        var directory = Files.createTempDirectory("asset-escaped-tokens");
        try {
            var empty = directory.resolve("empty.map");
            Files.writeString(empty, "");
            var link = CssLink.create(CssCatalogue.read(List.of()), "empty", false);
            String prefix = "react4j-asset:";
            var tokens = new ArrayList<String>();
            tokens.add(prefix.chars()
                    .mapToObj(value -> String.format(Locale.ROOT, "\\u%04x", value))
                    .collect(Collectors.joining()));
            for (int i = 0; i < prefix.length(); i++) {
                char value = prefix.charAt(i);
                var escapes = new ArrayList<>(List.of(
                        String.format(Locale.ROOT, "\\u%04x", (int) value),
                        String.format(Locale.ROOT, "\\u%04X", (int) value),
                        String.format(Locale.ROOT, "\\u{000%x}", (int) value),
                        String.format(Locale.ROOT, "\\x%02x", (int) value),
                        String.format(Locale.ROOT, "\\%o", (int) value),
                        String.format(Locale.ROOT, "\\%03o", (int) value)));
                if ("bfnrtv0123456789".indexOf(value) < 0) {
                    escapes.add("\\" + value);
                }
                for (var escape : escapes) {
                    tokens.add(prefix.substring(0, i) + escape + prefix.substring(i + 1));
                }
                for (var newline : List.of("\n", "\r", "\r\n")) {
                    tokens.add(prefix.substring(0, i) + "\\" + newline + prefix.substring(i));
                }
            }
            for (var token : tokens) {
                var error = expectThrows(
                        "Escaped token: " + token,
                        IllegalArgumentException.class,
                        () -> AssetJavaScript.finalizeBundle(
                                "window.result='" + token + "unknown';", empty, link, List.of(), Map.of()));
                assertTrue(
                        Objects.requireNonNull(error.getMessage()).startsWith("Asset URL token has no live binding:"),
                        error.getMessage());
            }
            for (String code : List.of(
                    "window.result='react4j\\u002dother:ordinary';",
                    "window.result='react4j-asse\\t:ordinary';",
                    "window.result='\\\\u0072eact4j-asset:ordinary';",
                    "// react4j\\u002dasset:comment\nwindow.result=1;")) {
                var result = AssetJavaScript.finalizeBundle(code, empty, link, List.of(), Map.of());
                assertEquals(result.text(), code + "\n//# sourceMappingURL=app.js.map\n");
            }
        } finally {
            delete(directory);
        }
    }

    private static void delete(Path directory) throws Exception {
        try (var paths = Files.walk(directory)) {
            for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }
}
