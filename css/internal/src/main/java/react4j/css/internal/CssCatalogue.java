package react4j.css.internal;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/** The deterministic collection shared by one JavaScript link and its CSS variants. */
public record CssCatalogue(Map<String, Resource> resources, String digest, Map<String, AssetResource> assets) {
    private record ParsedFragments(String source, CssFragments value) {}

    private record Snapshot(
            Map<String, Path> files,
            CssCatalogue catalogue,
            Map<String, ParsedFragments> fragments,
            Map<String, ParsedFragments> priorFragments) {
        @Nullable
        ParsedFragments find(String name, String source) {
            var current = fragments.get(name);
            if (null != current && current.source().equals(source)) {
                return current;
            }
            var prior = priorFragments.get(name);
            return null != prior && prior.source().equals(source) ? prior : null;
        }
    }

    // Sequential workers retain one catalogue, checking current paths and contents on every request.
    // Two successful fragment inventories cover alternating link graphs.
    private static @Nullable Snapshot last;

    public record Resource(CssResource metadata, String css, JsonObject map) {}

    public CssCatalogue {
        resources = Collections.unmodifiableMap(new TreeMap<>(resources));
        assets = Collections.unmodifiableMap(new TreeMap<>(assets));
        for (var entry : assets.entrySet()) {
            if (!entry.getKey().equals(entry.getValue().owner()) || resources.containsKey(entry.getKey())) {
                throw new IllegalArgumentException("Conflicting CSS and asset definition: " + entry.getKey());
            }
        }
    }

    public static CssCatalogue read(List<Path> trees) throws IOException {
        var files = files(trees);
        boolean worker = null != CssWorker.inputFiles();
        var contents = new TreeMap<String, String>();
        var hash = sha256();
        for (var entry : files.entrySet()) {
            String name = entry.getKey();
            String content = Files.readString(entry.getValue());
            contents.put(name, content);
            hash.update(
                    (name.length() + ":" + name + content.length() + ":" + content).getBytes(StandardCharsets.UTF_8));
        }
        String digest = HexFormat.of().formatHex(hash.digest());
        var previous = last;
        if (worker
                && null != previous
                && previous.files().equals(files)
                && previous.catalogue().digest().equals(digest)) {
            return previous.catalogue();
        }
        var definitions = new TreeMap<String, Resource>();
        var assets = new TreeMap<String, AssetResource>();
        var fragments = new ArrayList<CssFragments.Located>();
        var parsedFragments = new TreeMap<String, ParsedFragments>();
        for (var entry : files.entrySet()) {
            String name = entry.getKey();
            String content = Objects.requireNonNull(contents.get(name));
            if (name.endsWith(".css.fragments.json")) {
                String requester = name.substring(0, name.length() - ".css.fragments.json".length())
                        .replace('/', '.');
                if (!files.containsKey(CssResource.path(requester))) {
                    throw new IllegalArgumentException("Utility fragments without requesting CSS metadata: " + name);
                }
                var parsed = worker && null != previous ? previous.find(name, content) : null;
                if (null == parsed) {
                    parsed = new ParsedFragments(content, CssFragments.read(content, requester));
                }
                if (worker) {
                    parsedFragments.put(name, parsed);
                }
                for (var fragment : parsed.value().fragments()) {
                    fragments.add(
                            new CssFragments.Located(fragment, entry.getValue().toString()));
                }
                continue;
            }
            if (name.endsWith(".assets.json")) {
                String owner = name.substring(0, name.length() - ".assets.json".length())
                        .replace('/', '.');
                assets.put(owner, AssetResource.read(content, owner));
                continue;
            }
            if (!name.endsWith(".css")) {
                if (!files.containsKey(name.substring(0, name.lastIndexOf('.')))) {
                    throw new IllegalArgumentException("CSS metadata or source map without CSS: " + name);
                }
                continue;
            }
            Path mapPath = files.get(name + ".map");
            Path metadataPath = files.get(name + ".json");
            if (null == mapPath || null == metadataPath) {
                throw new IllegalArgumentException("Missing CSS source map or metadata: " + name);
            }
            String owner = name.substring(0, name.length() - 4).replace('/', '.');
            String file = entry.getValue().getFileName().toString();
            String reference = SourceMap.reference(file);
            if (!content.endsWith(reference)) {
                throw new IllegalArgumentException("Missing component sourceMappingURL: " + name);
            }
            definitions.put(
                    owner,
                    new Resource(
                            CssResource.read(Objects.requireNonNull(contents.get(name + ".json")), owner),
                            content.substring(0, content.length() - reference.length()),
                            readMap(Objects.requireNonNull(contents.get(name + ".map")), mapPath, file)));
        }
        var catalogue = new CssCatalogue(CssFragments.merge(definitions, fragments), digest, assets);
        if (worker) {
            last = new Snapshot(
                    Map.copyOf(files),
                    catalogue,
                    Map.copyOf(parsedFragments),
                    null == previous ? Map.of() : previous.fragments());
        }
        return catalogue;
    }

    static void project(Path input, Path output) throws IOException {
        var source = input.toFile().getCanonicalFile().toPath();
        var destination = output.toFile().getCanonicalFile().toPath();
        if (source.startsWith(destination) || destination.startsWith(source)) {
            throw new IllegalArgumentException("CSS resource input and output directories overlap");
        }
        var files = files(List.of(input));
        if (Files.exists(output)) {
            try (var paths = Files.walk(output)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
        Files.createDirectories(output);
        for (var path : files.values()) {
            var target = output.resolve(input.relativize(path));
            Files.createDirectories(Objects.requireNonNull(target.getParent()));
            Files.copy(path, target);
        }
    }

    private static Map<String, Path> files(List<Path> trees) throws IOException {
        var files = new TreeMap<String, Path>();
        var inputs = CssWorker.inputFiles();
        var declared = null == inputs
                ? null
                : inputs.stream().filter(CssCatalogue::resource).map(Path::of).toList();
        for (var tree : trees.stream().distinct().toList()) {
            try (var paths = null == declared
                    ? Files.walk(tree).filter(Files::isRegularFile)
                    : declared.stream().filter(path -> path.startsWith(tree))) {
                for (var path : paths.filter(
                                path -> resource(tree.relativize(path).toString()))
                        .sorted()
                        .toList()) {
                    String name = tree.relativize(path).toString().replace('\\', '/');
                    if (null != files.putIfAbsent(name, path)) {
                        throw new IllegalArgumentException("Duplicate CSS resource: " + name);
                    }
                }
            }
        }
        return files;
    }

    static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }

    private static boolean resource(String name) {
        return name.endsWith(".css")
                || name.endsWith(".css.map")
                || name.endsWith(".css.json")
                || name.endsWith(".assets.json")
                || name.endsWith(".css.fragments.json");
    }

    private static JsonObject readMap(String source, Path path, String cssName) {
        try {
            var map = JsonParser.parseString(source).getAsJsonObject();
            if (!map.has("version")
                    || !"3".equals(map.get("version").toString())
                    || !map.has("file")
                    || !cssName.equals(map.get("file").getAsString())
                    || !map.has("mappings")
                    || !map.has("sources")
                    || !map.has("sourcesContent")) {
                throw new IllegalArgumentException("Invalid component source map: " + path);
            }
            return map;
        } catch (JsonParseException | IllegalStateException e) {
            throw new IllegalArgumentException("Invalid component source map: " + path, e);
        }
    }
}
