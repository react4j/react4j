package react4j.css.processor;

import static org.testng.Assert.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.testng.annotations.Test;
import react4j.css.utility.language.UtilityLanguage;

public final class CssProviderJarTest {
    @Test
    public void packagesOnlyCompiledProvidersInStableOrderAndRejectsAmbiguousInputs() throws Exception {
        var directory = Files.createTempDirectory("css-provider-jar-");
        try {
            var prepared = UtilityLanguage.prepare(
                    new UtilityLanguage.Source("demo/rules.css", "@utility-rules; @utility red {color:red;}"));
            var bindings = new UtilityLanguage.Bindings(Set.of());
            var first = UtilityLanguage.bind(prepared, "demo.First", bindings);
            var second = UtilityLanguage.bind(prepared, "demo.Second", bindings);
            var entries = new LinkedHashMap<String, String>();
            entries.put(UtilityLanguage.compiledPath(second.owner()), second.compiledJson());
            entries.put("demo/Second.class", "unrelated Java output");
            entries.put(UtilityLanguage.COMPILED_PREFIX + "Helper.class", "co-located Java output");
            entries.put(UtilityLanguage.compiledPath(first.owner()), first.compiledJson());
            var input = directory.resolve("input.jar");
            writeJar(input, entries);
            var output = directory.resolve("output.jar");
            var repeated = directory.resolve("repeated.jar");
            CssProviderJar.main(new String[] {output.toString(), input.toString()});
            CssProviderJar.main(new String[] {repeated.toString(), input.toString()});
            assertEquals(Files.readAllBytes(output), Files.readAllBytes(repeated));
            try (var jar = new ZipFile(output.toFile())) {
                assertEquals(
                        jar.stream().map(ZipEntry::getName).toList(),
                        List.of(
                                UtilityLanguage.compiledPath(first.owner()),
                                UtilityLanguage.compiledPath(second.owner())));
                var json = new String(
                        jar.getInputStream(jar.getEntry(UtilityLanguage.compiledPath(first.owner())))
                                .readAllBytes(),
                        StandardCharsets.UTF_8);
                var restored = UtilityLanguage.readCompiled(prepared, first.owner(), bindings, true, json);
                assertEquals(
                        UtilityLanguage.expand(restored, List.of("red")),
                        UtilityLanguage.expand(first, List.of("red")));
            }
            expectThrows(IllegalArgumentException.class, () -> CssProviderJar.main(new String[0]));
            expectThrows(IllegalArgumentException.class, () -> CssProviderJar.main(new String[] {output.toString()}));
            expectThrows(
                    IllegalArgumentException.class,
                    () -> CssProviderJar.main(new String[] {output.toString(), input.toString(), input.toString()}));
            writeJar(input, Map.of(UtilityLanguage.COMPILED_PREFIX + "Only.class", "no compiled provider"));
            expectThrows(
                    IllegalArgumentException.class,
                    () -> CssProviderJar.main(new String[] {output.toString(), input.toString()}));
        } finally {
            try (var files = Files.walk(directory)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(file);
                }
            }
        }
    }

    private static void writeJar(Path path, Map<String, String> entries) throws Exception {
        try (var jar = new ZipOutputStream(Files.newOutputStream(path))) {
            jar.putNextEntry(new ZipEntry(UtilityLanguage.COMPILED_PREFIX));
            jar.closeEntry();
            for (var entry : entries.entrySet()) {
                jar.putNextEntry(new ZipEntry(entry.getKey()));
                jar.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                jar.closeEntry();
            }
        }
    }
}
