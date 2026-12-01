package react4j.css.internal;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Sequential Bazel worker transport; each action reads its current inputs without retained build state. */
public final class CssWorker {
    private static final ThreadLocal<List<String>> INPUT_FILES = new ThreadLocal<>();

    private CssWorker() {}

    static @Nullable List<String> inputFiles() {
        return INPUT_FILES.get();
    }

    @FunctionalInterface
    public interface Action {
        void run(List<String> arguments) throws IOException;
    }

    public static void run(String[] args, Action action) throws IOException {
        if (1 == args.length && "--persistent_worker".equals(args[0])) {
            serve(
                    new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                    new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8)),
                    action);
        } else {
            action.run(
                    1 == args.length && args[0].startsWith("@")
                            ? Files.readAllLines(Path.of(args[0].substring(1)))
                            : List.of(args));
        }
    }

    static void serve(BufferedReader input, BufferedWriter output, Action action) throws IOException {
        String line;
        while (null != (line = input.readLine())) {
            var request = JsonParser.parseString(line).getAsJsonObject();
            var arguments = request.getAsJsonArray("arguments").asList().stream()
                    .map(value -> value.getAsString())
                    .toList();
            var response = new JsonObject();
            response.addProperty(
                    "requestId",
                    request.has("requestId") ? request.get("requestId").getAsInt() : 0);
            var diagnostics = new ByteArrayOutputStream();
            var stdout = System.out;
            var stderr = System.err;
            int exitCode = 0;
            try (var capture = new PrintStream(diagnostics, false, StandardCharsets.UTF_8)) {
                System.setOut(capture);
                System.setErr(capture);
                try {
                    if (request.has("inputs")) {
                        INPUT_FILES.set(request.getAsJsonArray("inputs").asList().stream()
                                .map(value ->
                                        value.getAsJsonObject().get("path").getAsString())
                                .toList());
                    }
                    action.run(arguments);
                } catch (IOException | RuntimeException e) {
                    e.printStackTrace(capture);
                    exitCode = 1;
                } finally {
                    INPUT_FILES.remove();
                    System.setOut(stdout);
                    System.setErr(stderr);
                }
            }
            response.addProperty("exitCode", exitCode);
            response.addProperty("output", diagnostics.toString(StandardCharsets.UTF_8));
            output.write(response.toString());
            output.newLine();
            output.flush();
        }
    }
}
