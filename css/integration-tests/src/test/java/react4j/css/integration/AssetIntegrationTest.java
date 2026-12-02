package react4j.css.integration;

import static org.testng.Assert.*;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.testng.annotations.Test;
import react4j.css.internal.AssetResource;
import react4j.css.internal.SourceMap;

public final class AssetIntegrationTest {
    @Test
    public void reexportedResourcesKeepTheSameCssAndAuthoredMaps() throws Exception {
        var original = Path.of(Objects.requireNonNull(System.getProperty("assets.css")));
        String css = Files.readString(original)
                .replace(SourceMap.reference(original.getFileName().toString()), "");
        var map = JsonParser.parseString(Files.readString(Path.of(original + ".map")))
                .getAsJsonObject();
        map.remove("file");
        for (String property : List.of("assets.diamond", "assets.opaque")) {
            var file = Path.of(Objects.requireNonNull(System.getProperty(property)));
            assertEquals(
                    Files.readString(file)
                            .replace(SourceMap.reference(file.getFileName().toString()), ""),
                    css);
            var actualMap = JsonParser.parseString(Files.readString(Path.of(file + ".map")))
                    .getAsJsonObject();
            actualMap.remove("file");
            assertEquals(actualMap, map);
        }
    }

    @Test
    public void j2clPreservesDeclarationsAndBazelDeclaresTheirLogicalPaths() throws Exception {
        var tree = Path.of(Objects.requireNonNull(System.getProperty("assets.tree")));
        var manifest = Path.of(Objects.requireNonNull(System.getProperty("assets.catalogue")));
        var definitions = AssetResource.readTrees(List.of(tree));
        assertEquals(definitions.size(), 2);
        var media = Objects.requireNonNull(definitions.get("react4j.css.integration.AssetFixtures$Media"));
        assertEquals(media.implementation(), "react4j.css.integration.AssetFixtures_Assets_Media");
        var catalogue = AssetResource.catalogue(List.of(manifest));
        assertEquals(
                catalogue.keySet(), Set.of("react4j/css/integration/asset.svg", "react4j/css/integration/unused.svg"));
        AssetResource.validate(definitions, catalogue);
        String javascript =
                Files.readString(tree.resolve("react4j/css/integration/AssetFixtures_Assets_Media.impl.java.js"));
        assertTrue(javascript.contains("asset:react4j/css/integration/asset.svg"), javascript);
        assertFalse(javascript.contains("<svg"));
    }
}
