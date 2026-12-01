package react4j.css.processor;

import static org.testng.Assert.*;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipFile;
import org.testng.annotations.Test;
import react4j.css.internal.SourceMap;
import react4j.css.utility.language.UtilityLanguage;

public final class CssInputJarTest {
    @Test
    public void directOriginsAndNormalizedMapsPreserveAuthoredContentAndUtf16Columns() throws Exception {
        var directory = Files.createTempDirectory("native-input-origins-");
        try {
            for (String newline : List.of("\n", "\r\n", "\r")) {
                String normalized = "@utility-rules;\n/* \uD83D\uDE00 */ @utility first {color:red;}\n";
                String authored = normalized.replace("\n", newline);
                var source = directory.resolve("rules.css");
                Files.writeString(source, authored);
                var output = directory.resolve("rules.jar");
                CssInputJar.main(new String[] {output.toString(), "demo/rules.css", source.toString()});
                try (var jar = new ZipFile(output.toFile())) {
                    var descriptor = jar.stream()
                            .filter(entry -> entry.getName().endsWith(".rules.json"))
                            .findFirst()
                            .orElseThrow();
                    var json = new String(jar.getInputStream(descriptor).readAllBytes(), StandardCharsets.UTF_8);
                    var prepared = UtilityLanguage.readPrepared(json);
                    assertEquals(prepared.source().sourceMap().isEmpty(), "\n".equals(newline));
                    var checked = UtilityLanguage.bind(prepared, "demo.Rules", new UtilityLanguage.Bindings(Set.of()));
                    var expansion = UtilityLanguage.expand(checked, List.of("first"))
                            .expansions()
                            .get(0);
                    var lookup = new SourceMap.Lookup(
                            expansion.css(),
                            JsonParser.parseString(expansion.sourceMap()).getAsJsonObject());
                    var location = Objects.requireNonNull(
                            lookup.location(expansion.css().indexOf("color:")));
                    assertEquals(location.source(), "demo/rules.css");
                    assertEquals(location.content(), authored);
                    assertEquals(location.line(), 1);
                    assertEquals(location.column(), normalized.indexOf("color:") - normalized.indexOf('\n') - 1);
                }
            }
        } finally {
            try (var files = Files.walk(directory)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(file);
                }
            }
        }
    }

    @Test
    public void packagesExplicitInputsReproduciblyAndRejectsDuplicateOrInvalidRequests() throws Exception {
        var directory = Files.createTempDirectory("css-input-jar-");
        try {
            var source = directory.resolve("source.css");
            Files.writeString(source, ".flex {display:flex;}");
            var first = directory.resolve("first.jar");
            var second = directory.resolve("second.jar");
            CssInputJar.main(new String[] {first.toString(), "demo/theme-1/utilities.css", source.toString()});
            CssInputJar.main(new String[] {second.toString(), "demo/theme-1/utilities.css", source.toString()});
            assertEquals(Files.readAllBytes(first), Files.readAllBytes(second));
            try (var jar = new ZipFile(first.toFile())) {
                assertEquals(jar.size(), 2);
            }
            for (var args : List.of(
                    new String[0],
                    new String[] {"out"},
                    new String[] {"out", "name"},
                    new String[] {first.toString(), "../bad.css", source.toString()},
                    new String[] {first.toString(), "demo/a.css", source.toString(), "demo/a.css", source.toString()
                    })) {
                expectThrows(IllegalArgumentException.class, () -> CssInputJar.main(args));
            }
            Files.writeString(source, ".flex { color red; }");
            var invalid = expectThrows(
                    IllegalArgumentException.class,
                    () -> CssInputJar.main(new String[] {first.toString(), "demo/bad.css", source.toString()}));
            assertTrue(String.valueOf(invalid.getMessage()).contains("demo/bad.css:1:"), invalid.getMessage());
        } finally {
            try (var files = Files.walk(directory)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(file);
                }
            }
        }
    }
}
