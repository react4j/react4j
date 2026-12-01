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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.testng.annotations.Test;

public final class CssWorkerTest {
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
