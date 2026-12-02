package react4j.css.utility.language;

import static org.testng.Assert.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.testng.annotations.Test;

public final class CompiledProviderTest {
    private static final String RULES = """
        @utility-rules;
        @scale spacing .25rem;
        :root { --tone: red; }
        @keyframes pulse { to { opacity: 1; } }
        @utility text { color: var(--tone); }
        @utility animate { animation: pulse 1s; }
        @utility setup { container: card / inline-size; anchor-name: --pin; }
        @utility anchored { position-anchor: --pin; }
        @utility "p-{size}" (size: scale(spacing) | arbitrary(<length-percentage>)) { padding: param(size); }
        @variant hover { &:hover { @slot; } }
        @variant wide { @container card (inline-size > 10rem) { @slot; } }
        """;

    @Test
    public void restoredProviderPreservesSharedSymbolsExpansionsAndDiagnostics() {
        var prepared = UtilityLanguage.prepare(new UtilityLanguage.Source("demo.utilities.css", RULES));
        var bindings = new UtilityLanguage.Bindings(Set.of());
        var checked = UtilityLanguage.bind(prepared, "demo.Utilities", bindings);
        var restored = UtilityLanguage.readCompiled(prepared, checked.owner(), bindings, true, checked.compiledJson());
        var candidates = List.of(
                "text", "animate", "hover:text", "wide:text", "anchored", "p-5", "p-[2em]", "missing", "p-[red]");
        var expected = UtilityLanguage.expand(checked, candidates);
        assertEquals(expected.expansions().size(), 7);
        assertEquals(expected.diagnostics().size(), 2);
        assertEquals(UtilityLanguage.expand(restored, candidates), expected);
        assertEquals(restored.support(), checked.support());
        assertEquals(restored.fingerprint(), checked.fingerprint());
        assertEquals(restored.json(), checked.json());
    }

    @Test
    public void changedSourceOwnerAndBindingHooksRejectTheSnapshot() {
        var prepared = UtilityLanguage.prepare(new UtilityLanguage.Source("demo.utilities.css", RULES));
        var bindings = new UtilityLanguage.Bindings(Set.of());
        var checked = UtilityLanguage.bind(prepared, "demo.Utilities", bindings);
        String snapshot = checked.compiledJson();
        var changed = UtilityLanguage.prepare(
                new UtilityLanguage.Source("demo.utilities.css", RULES.replace("--tone: red", "--tone: blue")));
        expectThrows(
                IllegalArgumentException.class,
                () -> UtilityLanguage.readCompiled(changed, checked.owner(), bindings, true, snapshot));
        expectThrows(
                IllegalArgumentException.class,
                () -> UtilityLanguage.readCompiled(prepared, "demo.Renamed", bindings, true, snapshot));
        expectThrows(
                IllegalArgumentException.class,
                () -> UtilityLanguage.readCompiled(
                        prepared, checked.owner(), new UtilityLanguage.Bindings(Set.of("hook")), true, snapshot));
        expectThrows(
                IllegalArgumentException.class,
                () -> UtilityLanguage.readCompiled(
                        prepared, checked.owner(), bindings, true, snapshot.replace("\"version\":1", "\"version\":0")));
    }

    @Test
    public void equivalentCheckedDescriptorOrderRemainsAccepted() {
        var prepared = UtilityLanguage.prepare(new UtilityLanguage.Source("demo.utilities.css", RULES));
        var checked = UtilityLanguage.bind(
                prepared, "demo.Utilities", new UtilityLanguage.Bindings(Set.of("hookA", "hookB")));
        var descriptor = JsonParser.parseString(checked.json()).getAsJsonObject();
        var reordered = new JsonObject();
        for (var entry : new ArrayList<>(descriptor.entrySet()).reversed()) {
            reordered.add(entry.getKey(), entry.getValue());
        }
        var classes = new JsonArray();
        descriptor.getAsJsonArray("externalClasses").asList().reversed().forEach(classes::add);
        reordered.add("externalClasses", classes);
        UtilityLanguage.verifyChecked(checked, reordered.toString());
    }
}
