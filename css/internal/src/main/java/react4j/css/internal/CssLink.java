package react4j.css.internal;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/** Versioned evidence between the Closure compilation and independently rooted CSS bundles. */
public record CssLink(
        String link, String digest, boolean optimized, List<Value> values, CssNames names, List<Asset> assets) {
    public record Value(String owner, String implementation, CssResource.Binding binding) {
        public Value {
            CssResource.path(owner);
            CssResource.path(implementation);
        }

        public String id() {
            return owner + "#" + binding.method();
        }

        public String source() {
            return implementation.replace('.', '/') + ".impl.java.js";
        }
    }

    public record Asset(String owner, String implementation, AssetResource.Binding binding) {
        public Asset {
            CssResource.path(owner);
            CssResource.path(implementation);
        }

        public String id() {
            return owner + "#" + binding.method();
        }

        public String source() {
            return implementation.replace('.', '/') + ".impl.java.js";
        }

        public String token() {
            return "react4j-asset:" + id();
        }

        private JsonObject json() {
            var json = new JsonObject();
            json.addProperty("owner", owner);
            json.addProperty("implementation", implementation);
            json.addProperty("method", binding.method());
            json.addProperty("path", binding.path());
            return json;
        }
    }

    public CssLink {
        if (link.isBlank() || !digest.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid CSS link identity or catalogue digest");
        }
        if (!optimized && names.policy().compressed()) {
            throw new IllegalArgumentException("CSS compression requires an optimized link");
        }
        values = List.copyOf(values);
        assets = List.copyOf(assets);
        var ids = new HashSet<String>();
        for (var value : values) {
            if (!ids.add(value.id())) {
                throw new IllegalArgumentException("Duplicate CSS binding identity: " + value.id());
            }
        }
        for (var asset : assets) {
            if (!ids.add(asset.id())) {
                throw new IllegalArgumentException("Duplicate asset binding identity: " + asset.id());
            }
        }
    }

    public static CssLink create(CssCatalogue catalogue, String link, boolean optimized) {
        return create(catalogue, link, optimized, new CssNames.Policy(optimized, ""));
    }

    public static CssLink create(CssCatalogue catalogue, String link, boolean optimized, CssNames.Policy policy) {
        var values = new ArrayList<Value>();
        catalogue
                .resources()
                .values()
                .forEach(resource -> resource.metadata()
                        .bindings()
                        .forEach(binding -> values.add(new Value(
                                resource.metadata().owner(), resource.metadata().implementation(), binding))));
        var assets = new ArrayList<Asset>();
        catalogue
                .assets()
                .values()
                .forEach(resource -> resource.bindings()
                        .forEach(binding ->
                                assets.add(new Asset(resource.owner(), resource.implementation(), binding))));
        return new CssLink(link, catalogue.digest(), optimized, values, CssNames.create(catalogue, policy), assets);
    }

    public String json() {
        var json = header();
        var bindings = new JsonArray();
        for (var value : values) {
            var entry = value.binding().json();
            entry.addProperty("owner", value.owner());
            entry.addProperty("implementation", value.implementation());
            bindings.add(entry);
        }
        json.add("values", bindings);
        return json + "\n";
    }

    public static CssLink read(String source) {
        try {
            var json = document(source);
            var values = new ArrayList<Value>();
            for (var item : json.getAsJsonArray("values")) {
                var entry = item.getAsJsonObject();
                values.add(new Value(
                        string(entry, "owner"), string(entry, "implementation"), CssResource.Binding.read(entry)));
            }
            var optimized = json.get("optimized");
            if (!optimized.isJsonPrimitive() || !optimized.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException("CSS link requires boolean optimized");
            }
            return new CssLink(
                    string(json, "link"),
                    string(json, "digest"),
                    optimized.getAsBoolean(),
                    values,
                    CssNames.read(CssNames.Policy.read(json.getAsJsonObject("policy")), json.getAsJsonArray("names")),
                    readAssets(json));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid CSS link configuration: " + e.getMessage(), e);
        }
    }

    public String report(Set<String> live, String javascriptDigest) {
        if (!javascriptDigest.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid linked JavaScript digest");
        }
        validateLive(live);
        var json = header();
        json.addProperty("javascriptDigest", javascriptDigest);
        var entries = new JsonArray();
        live.stream().sorted().forEach(entries::add);
        json.add("live", entries);
        return json + "\n";
    }

    public Set<String> readReport(String source, String javascriptDigest) {
        try {
            var json = document(source);
            if (!link.equals(string(json, "link"))
                    || !digest.equals(string(json, "digest"))
                    || !javascriptDigest.equals(string(json, "javascriptDigest"))
                    || !Boolean.toString(optimized).equals(json.get("optimized").toString())
                    || !assets.equals(readAssets(json))
                    || !names.equals(CssNames.read(
                            CssNames.Policy.read(json.getAsJsonObject("policy")), json.getAsJsonArray("names")))) {
                throw new IllegalArgumentException(
                        "CSS liveness report does not match this JavaScript link and catalogue");
            }
            var live = new HashSet<String>();
            for (var value : json.getAsJsonArray("live")) {
                if (!value.isJsonPrimitive()
                        || !value.getAsJsonPrimitive().isString()
                        || !live.add(value.getAsString())) {
                    throw new IllegalArgumentException("CSS liveness report requires distinct binding IDs");
                }
            }
            validateLive(live);
            return Set.copyOf(live);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid CSS liveness report: " + e.getMessage(), e);
        }
    }

    private void validateLive(Set<String> live) {
        var known = new HashSet<String>();
        values.forEach(value -> known.add(value.id()));
        assets.forEach(value -> known.add(value.id()));
        if (!known.containsAll(live)) {
            throw new IllegalArgumentException("Unknown live CSS binding");
        }
    }

    private JsonObject header() {
        var json = new JsonObject();
        json.addProperty("version", 4);
        json.addProperty("link", link);
        json.addProperty("digest", digest);
        json.addProperty("optimized", optimized);
        json.add("policy", names.policy().json());
        json.add("names", names.json());
        var files = new JsonArray();
        assets.forEach(asset -> files.add(asset.json()));
        json.add("assets", files);
        return json;
    }

    private static JsonObject document(String source) {
        var json = JsonParser.parseString(source).getAsJsonObject();
        if (!json.has("version") || !"4".equals(json.get("version").toString())) {
            throw new IllegalArgumentException("Unsupported CSS link evidence version");
        }
        return json;
    }

    private static List<Asset> readAssets(JsonObject json) {
        var assets = new ArrayList<Asset>();
        for (var value : json.getAsJsonArray("assets")) {
            var item = value.getAsJsonObject();
            assets.add(new Asset(
                    string(item, "owner"),
                    string(item, "implementation"),
                    new AssetResource.Binding(string(item, "method"), string(item, "path"))));
        }
        return List.copyOf(assets);
    }

    private static String string(JsonObject json, String key) {
        var value = json.get(key);
        if (null == value
                || !value.isJsonPrimitive()
                || !value.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("CSS link requires a string " + key);
        }
        return value.getAsString();
    }

    public static String digest(Path javascript) throws IOException {
        var digest = CssCatalogue.sha256();
        try (var input = Files.newInputStream(javascript)) {
            var buffer = new byte[64 * 1024];
            for (int count; -1 != (count = input.read(buffer)); ) {
                digest.update(buffer, 0, count);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    public static String digest(byte[] bytes) {
        return HexFormat.of().formatHex(CssCatalogue.sha256().digest(bytes));
    }

    private record CssAssets(Set<String> css, Set<String> paths) {}

    // Keep the last two distinct successful inventories for alternating link graphs.
    private static List<CssAssets> recentCssAssets = List.of();

    public static void validateCssAssets(CssCatalogue catalogue, Map<String, String> files) {
        var recent = recentCssAssets;
        var eligible = recent.stream()
                .filter(assets -> assets.paths().equals(files.keySet()))
                .toList();
        var current = new HashSet<String>();
        for (var resource : catalogue.resources().values()) {
            String css = resource.css();
            if (current.add(css)
                    && eligible.stream().noneMatch(assets -> assets.css().contains(css))) {
                CssUrls.edits(
                        css,
                        value -> CssUrls.checked(value, (path, suffix) -> {
                            AssetResource.validatePath(path);
                            if (!files.containsKey(path)) {
                                throw new IllegalArgumentException("Missing declared CSS asset: " + path);
                            }
                            return "asset:" + path + suffix;
                        }));
            }
        }
        for (var assets : eligible) {
            if (assets.css().equals(current)) {
                if (assets != recent.get(0)) {
                    recentCssAssets = List.of(assets, recent.get(0));
                }
                return;
            }
        }
        var verified = new CssAssets(current, Set.copyOf(files.keySet()));
        recentCssAssets = recent.isEmpty() ? List.of(verified) : List.of(verified, recent.get(0));
    }

    public static void main(String[] args) throws IOException {
        CssWorker.run(args, arguments -> {
            if (3 == arguments.size() && "--project-resources".equals(arguments.get(0))) {
                CssCatalogue.project(Path.of(arguments.get(1)), Path.of(arguments.get(2)));
            } else {
                configure(arguments);
            }
        });
    }

    private static void configure(List<String> args) throws IOException {
        var trees = new ArrayList<Path>();
        var options = new TreeMap<String, String>();
        var defines = new ArrayList<String>();
        var manifests = new ArrayList<Path>();
        for (int i = 0; i < args.size(); i += 2) {
            if (i + 1 == args.size()) {
                throw new IllegalArgumentException("Missing CSS catalogue option value");
            }
            String option = args.get(i);
            String value = args.get(i + 1);
            if ("--define".equals(option)) {
                defines.add(value);
            } else if ("--asset-catalogue".equals(option)) {
                manifests.add(Path.of(value));
            } else if ("--input".equals(option)) {
                trees.add(Path.of(value));
            } else if (!Set.of("--link", "--mode", "--output").contains(option)
                    || null != options.putIfAbsent(option, value)) {
                throw new IllegalArgumentException("Unknown or repeated CSS catalogue option: " + option);
            }
        }
        if (3 != options.size() || !Set.of("optimized", "retain").contains(options.get("--mode"))) {
            throw new IllegalArgumentException("Expected --link, --mode (optimized or retain), --output");
        }
        var catalogue = CssCatalogue.read(trees);
        var files = AssetResource.catalogue(manifests);
        AssetResource.validate(catalogue.assets(), files);
        validateCssAssets(catalogue, files);
        Files.writeString(
                Path.of(options.get("--output")),
                create(
                                catalogue,
                                Objects.requireNonNull(options.get("--link")),
                                "optimized".equals(options.get("--mode")),
                                CssNames.Policy.defines(defines, "optimized".equals(options.get("--mode"))))
                        .json());
    }
}
