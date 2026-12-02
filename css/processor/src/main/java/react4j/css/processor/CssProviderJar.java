package react4j.css.processor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import react4j.css.utility.language.UtilityLanguage;

/** Packages producer-checked native utility bindings for compilation classpaths. */
public final class CssProviderJar {
    private CssProviderJar() {}

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: CssProviderJar output.jar provider.jar [...]");
        }
        var entries = new TreeMap<String, byte[]>();
        for (int i = 1; i < args.length; i++) {
            try (var jar = new ZipFile(args[i])) {
                for (var entry : jar.stream()
                        .filter(e -> !e.isDirectory()
                                && e.getName().startsWith(UtilityLanguage.COMPILED_PREFIX)
                                && e.getName().endsWith(".json"))
                        .toList()) {
                    if (null
                            != entries.putIfAbsent(
                                    entry.getName(), jar.getInputStream(entry).readAllBytes())) {
                        throw new IllegalArgumentException("Duplicate compiled CSS provider: " + entry.getName());
                    }
                }
            }
        }
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("No compiled native CSS providers in Java outputs");
        }
        try (var output = new ZipOutputStream(Files.newOutputStream(Path.of(args[0])))) {
            for (var entry : entries.entrySet()) {
                var file = new ZipEntry(entry.getKey());
                file.setTime(0);
                output.putNextEntry(file);
                output.write(entry.getValue());
                output.closeEntry();
            }
        }
    }
}
