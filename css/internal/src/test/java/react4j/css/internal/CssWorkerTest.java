package react4j.css.internal;

import static org.testng.Assert.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.testng.annotations.Test;

public final class CssWorkerTest {
    @Test
    public void resourceProjectionPreservesBytesAndRemovesOldInputs() throws Exception {
        var directory = Files.createTempDirectory("css-resources");
        try {
            var tree = Files.createDirectory(directory.resolve("input"));
            var input = Files.createDirectory(tree.resolve("demo"));
            var output = directory.resolve("output");
            String source = "class Button { /* complete Java source */ }";
            write(tree, "demo/Button", ".root{color:red;}", source);
            Files.writeString(
                    input.resolve("Button.css.fragments.json"), new CssFragments("demo.Button", List.of()).json());
            Files.writeString(
                    input.resolve("Media.assets.json"),
                    new AssetResource(
                                    "demo.Media",
                                    "demo.Assets_Media",
                                    List.of(new AssetResource.Binding("icon", "demo/icon.svg")))
                            .json());
            Files.writeString(input.resolve("View.js"), "JavaScript is not a CSS input");
            Files.writeString(input.resolve("View.js.map"), "JavaScript map");
            CssLink.main(new String[] {"--project-resources", tree.toString(), output.toString()});
            try (var paths = Files.walk(output)) {
                assertEquals(
                        paths.filter(Files::isRegularFile)
                                .map(output::relativize)
                                .collect(Collectors.toSet()),
                        Set.of(
                                Path.of("demo", "Button.css"),
                                Path.of("demo", "Button.css.map"),
                                Path.of("demo", "Button.css.json"),
                                Path.of("demo", "Button.css.fragments.json"),
                                Path.of("demo", "Media.assets.json")));
            }
            for (String name : List.of(
                    "Button.css",
                    "Button.css.map",
                    "Button.css.json",
                    "Button.css.fragments.json",
                    "Media.assets.json")) {
                assertEquals(
                        Files.readAllBytes(output.resolve("demo/" + name)), Files.readAllBytes(input.resolve(name)));
            }
            var catalogue = CssCatalogue.read(List.of(output));
            assertEquals(catalogue.resources().keySet(), Set.of("demo.Button"));
            assertEquals(catalogue.assets().keySet(), Set.of("demo.Media"));
            assertTrue(String.valueOf(
                            expectThrows(IllegalArgumentException.class, () -> CssCatalogue.read(List.of(tree, output)))
                                    .getMessage())
                    .contains("Duplicate CSS resource"));
            var outside = directory.resolve("Outside.css");
            Files.writeString(outside, "body{color:blue;}");
            var requests = new StringBuilder();
            for (int id = 1; id <= 2; id++) {
                var request = new JsonObject();
                request.addProperty("requestId", id);
                var arguments = new JsonArray();
                List.of("--project-resources", tree.toString(), output.toString())
                        .forEach(arguments::add);
                request.add("arguments", arguments);
                var inputs = new JsonArray();
                try (var paths = Files.walk(tree)) {
                    for (var path : paths.filter(Files::isRegularFile).toList()) {
                        if (1 == id || !path.getFileName().toString().endsWith(".assets.json")) {
                            var entry = new JsonObject();
                            entry.addProperty("path", path.toString());
                            inputs.add(entry);
                        }
                    }
                }
                var sibling = new JsonObject();
                sibling.addProperty("path", outside.toString());
                inputs.add(sibling);
                request.add("inputs", inputs);
                requests.append(request).append('\n');
            }
            var responses = new StringWriter();
            CssWorker.serve(
                    new BufferedReader(new StringReader(requests.toString())),
                    new BufferedWriter(responses),
                    args -> CssLink.main(args.toArray(String[]::new)));
            var lines =
                    responses.toString().lines().map(JsonParser::parseString).toList();
            assertEquals(lines.size(), 2);
            for (var line : lines) {
                assertEquals(line.getAsJsonObject().get("exitCode").getAsInt(), 0, line.toString());
            }
            assertFalse(Files.exists(output.resolve("Outside.css")));
            assertTrue(Files.exists(input.resolve("Media.assets.json")));
            assertFalse(Files.exists(output.resolve("demo/Media.assets.json")));
            for (var overlapping : List.of(tree, input, directory)) {
                expectThrows(IllegalArgumentException.class, () -> CssCatalogue.project(tree, overlapping));
            }
            assertTrue(Files.exists(input.resolve("Button.css")));
            String css = Files.readString(output.resolve("demo/Button.css"));
            String updated = source + "\n// new Java text outside the CSS";
            write(tree, "demo/Button", ".root{color:red;}", updated);
            CssCatalogue.project(tree, output);
            assertEquals(Files.readString(output.resolve("demo/Button.css")), css);
            assertEquals(
                    JsonParser.parseString(Files.readString(output.resolve("demo/Button.css.map")))
                            .getAsJsonObject()
                            .getAsJsonArray("sourcesContent")
                            .get(0)
                            .getAsString(),
                    updated);
            if ("/".equals(input.getFileSystem().getSeparator())) {
                var literalPath = input.resolve("literal\\name.css");
                Files.writeString(literalPath, "body{color:gold;}");
                CssCatalogue.project(tree, output);
                assertEquals(
                        Files.readString(output.resolve("demo").resolve(literalPath.getFileName())),
                        "body{color:gold;}");
                assertFalse(Files.exists(output.resolve("demo/literal/name.css")));
            }
            Files.move(input, input.resolveSibling("renamed"));
            CssCatalogue.project(tree, output);
            assertFalse(Files.exists(output.resolve("demo")));
            assertEquals(Files.readString(output.resolve("renamed/Button.css")), css);
            try (var paths = Files.walk(input.resolveSibling("renamed"))) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
            CssCatalogue.project(tree, output);
            try (var paths = Files.list(output)) {
                assertEquals(paths.count(), 0);
            }
        } finally {
            try (var paths = Files.walk(directory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    public void resourceProjectionUsesAnEmptyWorkerInventoryWithoutReadingTheTree() throws Exception {
        var directory = Files.createTempDirectory("css-resources-empty");
        try {
            var input = directory.resolve("input");
            var output = directory.resolve("output");
            var request = new JsonObject();
            request.addProperty("requestId", 1);
            var arguments = new JsonArray();
            List.of("--project-resources", input.toString(), output.toString()).forEach(arguments::add);
            request.add("arguments", arguments);
            request.add("inputs", new JsonArray());
            var responses = new StringWriter();
            CssWorker.serve(
                    new BufferedReader(new StringReader(request + "\n")),
                    new BufferedWriter(responses),
                    args -> CssLink.main(args.toArray(String[]::new)));
            assertEquals(
                    JsonParser.parseString(responses.toString())
                            .getAsJsonObject()
                            .get("exitCode")
                            .getAsInt(),
                    0,
                    responses.toString());
            assertFalse(Files.exists(input));
            try (var paths = Files.list(output)) {
                assertEquals(paths.count(), 0);
            }
            expectThrows(IOException.class, () -> CssCatalogue.project(input, output));
        } finally {
            try (var paths = Files.walk(directory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    public void resourceProjectionRejectsOverlapThroughASymbolicParent() throws Exception {
        if (!"/".equals(Path.of(".").getFileSystem().getSeparator())) {
            return;
        }
        var directory = Files.createTempDirectory("css-resources-overlap");
        try {
            var tree = Files.createDirectory(directory.resolve("input"));
            var file = tree.resolve("Button.css");
            Files.writeString(file, ".root{color:red;}");
            var alias = Files.createSymbolicLink(directory.resolve("alias"), directory);
            expectThrows(IllegalArgumentException.class, () -> CssCatalogue.project(tree, alias.resolve("input")));
            assertEquals(Files.readString(file), ".root{color:red;}");
        } finally {
            try (var paths = Files.walk(directory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    public void cataloguesReuseOnlyMatchingFilesAndCompleteSourceContents() throws Exception {
        var directory = Files.createTempDirectory("css-worker-catalogue");
        try {
            var tree = Files.createDirectory(directory.resolve("input"));
            var shared = Files.createDirectory(directory.resolve("shared"));
            write(tree, "Button", ".root{color:red;}", "class Button { /* red */ }");
            Files.writeString(tree.resolve("View.js"), "before");
            var requests = new StringBuilder();
            for (int id = 1; id <= 9; id++) {
                var request = new JsonObject();
                request.addProperty("requestId", id);
                request.add("arguments", new JsonArray());
                var inputs = new JsonArray();
                var owners = new TreeMap<Path, String>();
                owners.put(tree, id < 5 ? "Button" : "Renamed");
                if (id >= 6) {
                    owners.put(shared, "Shared");
                }
                for (var owner : owners.entrySet()) {
                    for (String suffix : List.of(".css", ".css.map", ".css.json")) {
                        if (8 != id || !".css.json".equals(suffix) || !tree.equals(owner.getKey())) {
                            var input = new JsonObject();
                            var file = owner.getKey().resolve(owner.getValue() + suffix);
                            input.addProperty("path", file.toString());
                            inputs.add(input);
                        }
                    }
                }
                var javascript = new JsonObject();
                javascript.addProperty("path", tree.resolve("View.js").toString());
                inputs.add(javascript);
                request.add("inputs", inputs);
                requests.append(request).append('\n');
            }
            var catalogues = new ArrayList<CssCatalogue>();
            var responses = new StringWriter();
            int[] invocation = {0};
            CssWorker.serve(
                    new BufferedReader(new StringReader(requests.toString())), new BufferedWriter(responses), args -> {
                        int id = ++invocation[0];
                        switch (id) {
                            case 2 -> Files.writeString(tree.resolve("View.js"), "after");
                            case 3 -> write(tree, "Button", ".root{color:blue;}", "class Button { /* blue */ }");
                            case 4 ->
                                write(
                                        tree,
                                        "Button",
                                        ".root{color:blue;}",
                                        "class Button { /* blue; new Java text */ }");
                            case 5 -> {
                                for (String suffix : List.of(".css", ".css.map", ".css.json")) {
                                    Files.delete(tree.resolve("Button" + suffix));
                                }
                                write(tree, "Renamed", ".root{color:blue;}", "class Renamed {}");
                            }
                            case 6 -> write(shared, "Shared", ".shared{color:green;}", "class Shared { /* green */ }");
                            case 7 -> write(shared, "Shared", ".shared{color:gold;}", "class Shared { /* gold */ }");
                            case 8 -> Files.delete(tree.resolve("Renamed.css.json"));
                            case 9 -> write(tree, "Renamed", ".root{color:blue;}", "class Renamed {}");
                            default -> {}
                        }
                        catalogues.add(CssCatalogue.read(List.of(tree, shared)));
                    });
            var lines =
                    responses.toString().lines().map(JsonParser::parseString).toList();
            assertEquals(lines.size(), 9);
            for (int i = 0; i < lines.size(); i++) {
                assertEquals(lines.get(i).getAsJsonObject().get("exitCode").getAsInt(), 7 == i ? 1 : 0);
            }
            assertEquals(catalogues.size(), 8);
            assertSame(catalogues.get(0), catalogues.get(1));
            assertEquals(resource(catalogues.get(2), "Button").css(), ".root{color:blue;}");
            assertNotEquals(catalogues.get(1).digest(), catalogues.get(2).digest());
            assertEquals(
                    resource(catalogues.get(2), "Button").css(),
                    resource(catalogues.get(3), "Button").css());
            assertNotEquals(catalogues.get(2).digest(), catalogues.get(3).digest());
            assertEquals(
                    resource(catalogues.get(3), "Button")
                            .map()
                            .getAsJsonArray("sourcesContent")
                            .get(0)
                            .getAsString(),
                    "class Button { /* blue; new Java text */ }");
            assertEquals(catalogues.get(4).resources().keySet(), Set.of("Renamed"));
            assertEquals(catalogues.get(5).resources().keySet(), Set.of("Renamed", "Shared"));
            assertNotEquals(catalogues.get(5).digest(), catalogues.get(6).digest());
            assertEquals(resource(catalogues.get(6), "Shared").css(), ".shared{color:gold;}");
            assertSame(catalogues.get(6), catalogues.get(7));
            write(shared, "Shared", ".shared{color:purple;}", "class Shared { /* purple */ }");
            assertEquals(
                    resource(CssCatalogue.read(List.of(tree, shared)), "Shared").css(), ".shared{color:purple;}");
        } finally {
            try (var paths = Files.walk(directory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    private static CssCatalogue.Resource resource(CssCatalogue catalogue, String owner) {
        return Objects.requireNonNull(catalogue.resources().get(owner), owner);
    }

    private static void write(Path tree, String owner, String css, String source) throws IOException {
        String file = owner.substring(owner.lastIndexOf('/') + 1) + ".css";
        Files.writeString(tree.resolve(owner + ".css"), css + SourceMap.reference(file));
        Files.writeString(
                tree.resolve(owner + ".css.map"),
                new SourceMap.Writer()
                        .append(css, new SourceMap.Location(owner + ".java", source, 0, 0))
                        .map(file));
        Files.writeString(
                tree.resolve(owner + ".css.json"),
                new CssResource(
                                owner.replace('/', '.'),
                                CssResource.Kind.GLOBAL,
                                List.of(),
                                List.of(),
                                "",
                                List.of(),
                                List.of(),
                                List.of(),
                                List.of())
                        .json());
    }

    @Test
    public void sequentialRequestsReadChangedInputsAndRecoverAfterFailure() throws Exception {
        var directory = Files.createTempDirectory("css-worker");
        var stdout = System.out;
        var stderr = System.err;
        try {
            var tree = Files.createDirectory(directory.resolve("input"));
            var css = tree.resolve("Button.css");
            Files.writeString(css, ".root{color:red;}" + SourceMap.reference("Button.css"));
            Files.writeString(
                    tree.resolve("Button.css.map"),
                    new SourceMap.Writer().append(".root{color:red;}").map("Button.css"));
            var metadata = new CssResource(
                    "Button",
                    CssResource.Kind.GLOBAL,
                    List.of(),
                    List.of(),
                    "",
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of());
            Files.writeString(tree.resolve("Button.css.json"), metadata.json());
            var output = directory.resolve("link.json");
            var arguments = List.of(
                    "--output", output.toString(), "--link", "//:app", "--mode", "retain", "--input", tree.toString());
            var request = new JsonObject();
            var values = new JsonArray();
            arguments.forEach(values::add);
            request.add("arguments", values);
            var requests = new StringBuilder();
            for (int id = 1; id <= 4; id++) {
                request.addProperty("requestId", id);
                var inputs = new JsonArray();
                for (String file : List.of("Button.css", "Button.css.map", "Button.css.json")) {
                    if (2 != id || !"Button.css".equals(file)) {
                        var input = new JsonObject();
                        input.addProperty("path", tree.resolve(file).toString());
                        inputs.add(input);
                    }
                }
                request.add("inputs", inputs);
                requests.append(request).append('\n');
            }
            var configurations = new ArrayList<String>();
            var responses = new StringWriter();
            int[] invocation = {0};
            CssWorker.serve(
                    new BufferedReader(new StringReader(requests.toString())), new BufferedWriter(responses), args -> {
                        int call = ++invocation[0];
                        if (2 == call) {
                            Files.delete(css);
                        } else if (3 == call) {
                            Files.writeString(css, ".root{color:blue;}" + SourceMap.reference("Button.css"));
                        }
                        System.out.println("request " + call);
                        System.err.println("diagnostic " + call);
                        CssLink.main(args.toArray(String[]::new));
                        configurations.add(Files.readString(output));
                    });
            var lines =
                    responses.toString().lines().map(JsonParser::parseString).toList();
            assertEquals(lines.size(), 4);
            for (int i = 0; i < lines.size(); i++) {
                var response = lines.get(i).getAsJsonObject();
                assertEquals(response.get("requestId").getAsInt(), i + 1);
                assertEquals(response.get("exitCode").getAsInt(), 1 == i ? 1 : 0);
                String diagnostic = response.get("output").getAsString();
                assertTrue(diagnostic.contains("request " + (i + 1)));
                assertTrue(diagnostic.contains("diagnostic " + (i + 1)));
            }
            assertTrue(
                    lines.get(1).getAsJsonObject().get("output").getAsString().contains("without CSS"));
            assertNotEquals(
                    CssLink.read(configurations.get(0)).digest(),
                    CssLink.read(configurations.get(1)).digest());
            assertEquals(configurations.get(1), configurations.get(2));
            Files.writeString(tree.resolve("More.css"), "body{margin:0;}" + SourceMap.reference("More.css"));
            Files.writeString(
                    tree.resolve("More.css.map"),
                    new SourceMap.Writer().append("body{margin:0;}").map("More.css"));
            Files.writeString(
                    tree.resolve("More.css.json"),
                    new CssResource(
                                    "More",
                                    CssResource.Kind.GLOBAL,
                                    List.of(),
                                    List.of(),
                                    "",
                                    List.of(),
                                    List.of(),
                                    List.of(),
                                    List.of())
                            .json());
            CssLink.main(arguments.toArray(String[]::new));
            assertNotEquals(
                    CssLink.read(Files.readString(output)).digest(),
                    CssLink.read(configurations.get(2)).digest());
            assertSame(System.out, stdout);
            assertSame(System.err, stderr);
        } finally {
            try (var paths = Files.walk(directory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    public void directAndFlagFileInvocationsHaveTheSameArguments() throws Exception {
        var file = Files.createTempFile("css-worker", ".params");
        try {
            Files.writeString(file, "first\nsecond\n");
            var invocations = new ArrayList<List<String>>();
            CssWorker.run(new String[] {"@" + file}, invocations::add);
            CssWorker.run(new String[] {"first", "second"}, invocations::add);
            assertEquals(invocations, List.of(List.of("first", "second"), List.of("first", "second")));
            var response = new StringWriter();
            CssWorker.serve(
                    new BufferedReader(new StringReader("{\"arguments\":[]}\n")),
                    new BufferedWriter(response),
                    arguments -> assertTrue(arguments.isEmpty()));
            assertEquals(
                    JsonParser.parseString(response.toString())
                            .getAsJsonObject()
                            .get("requestId")
                            .getAsInt(),
                    0);
        } finally {
            Files.delete(file);
        }
    }
}
