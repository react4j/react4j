package react4j.css.utility.language;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import react4j.css.internal.CssIdentity;
import react4j.css.internal.CssResource;
import react4j.css.internal.CssSyntax;
import react4j.css.internal.CssTokens;
import react4j.css.internal.CssUtilityBinding;
import react4j.css.internal.SourceMap;

/** Pure JVM rule preparation, checking and stateless expansion. No operation performs I/O. */
public final class UtilityLanguage {
    // Javac must be able to find the resource through its classpath package index.
    public static final String COMPILED_PREFIX = "react4j_css_providers/";

    // Advance when producer-only checks or persisted binding meanings change.
    private static final int COMPILED_VERSION = 1;

    public static String compiledPath(String owner) {
        return COMPILED_PREFIX + owner.replace('.', '/') + ".json";
    }

    private static int version(String kind) {
        return "compiled-provider".equals(kind) ? COMPILED_VERSION : "prepared".equals(kind) ? 2 : 1;
    }

    static final class Locations {
        private final Source source;
        private final SourceMap.@Nullable Lookup lookup;
        private final int[] lines;

        private Locations(Source source) {
            this.source = source;
            String text = source.text();
            lookup = source.sourceMap().isEmpty()
                    ? null
                    : new SourceMap.Lookup(
                            text, JsonParser.parseString(source.sourceMap()).getAsJsonObject());
            lines = new int[1 + (int) text.chars().filter(c -> '\n' == c).count()];
            int line = 1;
            for (int i = 0; i < text.length(); i++) {
                if ('\n' == text.charAt(i)) {
                    lines[line++] = i + 1;
                }
            }
        }

        private SourceMap.Location location(int offset) {
            var mapped = null == lookup ? null : lookup.location(offset);
            if (null != mapped) {
                return mapped;
            }
            int line = Arrays.binarySearch(lines, offset);
            if (line < 0) {
                line = -line - 2;
            }
            return new SourceMap.Location(source.name(), source.text(), line, offset - lines[line]);
        }
    }

    private UtilityLanguage() {}

    public record Source(String name, String text, String sourceMap) {
        public Source(String name, String text) {
            this(name, text, "");
        }
    }

    public record Origin(String source, int start, int end, int line, int column) {}

    public record Diagnostic(
            String code, String message, Origin origin, List<Origin> related, Map<String, String> facts) {
        public Diagnostic {
            related = List.copyOf(related);
            facts = Map.copyOf(facts);
        }

        public String render() {
            var text = new StringBuilder(origin.source() + ":" + (origin.line() + 1) + ":" + (origin.column() + 1)
                    + ": " + code + ": " + message);
            if (facts.containsKey("candidate")) {
                text.append("\n  Candidate: ").append(facts.get("candidate"));
            }
            for (var entry : facts.entrySet().stream()
                    .filter(entry -> Set.of(
                                    "rule",
                                    "expectedType",
                                    "sources",
                                    "allowedTokens",
                                    "suggestions",
                                    "suggestedTemplate",
                                    "payload")
                            .contains(entry.getKey()))
                    .sorted(Map.Entry.comparingByKey())
                    .toList()) {
                text.append("\n  ").append(entry.getKey()).append(": ").append(entry.getValue());
            }
            for (var definition : related) {
                text.append("\n  Defined at ")
                        .append(definition.source())
                        .append(":")
                        .append(definition.line() + 1)
                        .append(":")
                        .append(definition.column() + 1);
            }
            return text.toString();
        }
    }

    public static final class Failure extends IllegalArgumentException {
        private final Diagnostic diagnostic;

        private Failure(Diagnostic diagnostic) {
            super(diagnostic.render());
            this.diagnostic = diagnostic;
        }

        public Diagnostic diagnostic() {
            return diagnostic;
        }
    }

    public record Stability(boolean all, Set<CssResource.SymbolId> symbols) {
        public Stability {
            symbols = Set.copyOf(symbols);
        }
    }

    public record Bindings(
            Set<String> externalClasses,
            CssUtilityBinding.Context context,
            Set<String> exportedIds,
            Set<String> exportedAnimations,
            Stability stability) {
        public Bindings(Set<String> externalClasses) {
            this(
                    externalClasses,
                    CssUtilityBinding.Context.empty(),
                    Set.of(),
                    Set.of(),
                    new Stability(false, Set.of()));
        }

        public Bindings(Set<String> externalClasses, CssUtilityBinding.Context context) {
            this(externalClasses, context, Set.of(), Set.of(), new Stability(false, Set.of()));
        }

        public Bindings {
            externalClasses = Set.copyOf(externalClasses);
            exportedIds = Set.copyOf(exportedIds);
            exportedAnimations = Set.copyOf(exportedAnimations);
        }
    }

    public record Description(
            String name, String parameterType, List<String> sources, String interval, String template, Origin origin) {
        public Description {
            sources = List.copyOf(sources);
        }
    }

    public record TokenGroup(String name, String type, Map<String, String> values, Map<String, Origin> origins) {
        public TokenGroup {
            values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
            origins = Map.copyOf(origins);
        }
    }

    public record BoundCheck(String interval, String value, String status) {}

    public record Trace(
            String rule,
            String argument,
            String resolvedValue,
            Origin definition,
            List<Origin> related,
            List<BoundCheck> checks) {
        public Trace {
            related = List.copyOf(related);
            checks = List.copyOf(checks);
        }
    }

    public record Expansion(
            String candidate,
            String className,
            String orderKey,
            String css,
            String sourceMap,
            List<Trace> trace,
            CssResource metadata) {
        public Expansion {
            trace = List.copyOf(trace);
        }
    }

    public record Batch(List<Expansion> expansions, List<Diagnostic> diagnostics) {
        public Batch {
            expansions = List.copyOf(expansions);
            diagnostics = List.copyOf(diagnostics);
        }
    }

    public static final class Prepared {
        private final RuleLibrary rules;
        private final String sourceDigest;
        private final String probeProperty;

        private Prepared(RuleLibrary rules) {
            this.rules = rules;
            sourceDigest = digest(rules.source.text());
            probeProperty = "react4j-utility-" + sourceDigest;
        }

        public Source source() {
            return rules.source;
        }

        public String json() {
            var json = envelope("prepared", rules.source);
            json.addProperty("sourceDigest", sourceDigest);
            json.add("model", rules.json());
            return json.toString();
        }

        public Map<String, String> scales() {
            return Collections.unmodifiableMap(rules.scales);
        }

        public List<TokenGroup> tokens() {
            return rules.tokens.entrySet().stream()
                    .map(entry -> {
                        var origins = new LinkedHashMap<String, Origin>();
                        entry.getValue()
                                .offsets()
                                .forEach((key, offset) -> origins.put(key, origin(rules.locations, offset)));
                        return new TokenGroup(
                                entry.getKey(),
                                entry.getValue().type(),
                                entry.getValue().values(),
                                origins);
                    })
                    .toList();
        }

        public List<Description> utilities() {
            return descriptions(rules, rules.utilities);
        }

        public List<Description> variants() {
            return descriptions(rules, rules.variants);
        }
    }

    public static final class Checked {
        private final Prepared prepared;
        private final String owner;
        private final Bindings bindings;
        private final CssUtilityBinding.Bound support;
        private final CssUtilityBinding.Provider provider;
        private final Set<String> anchors;
        private final String fingerprint;

        private Checked(
                Prepared prepared,
                String owner,
                Bindings bindings,
                CssUtilityBinding.Provider provider,
                CssUtilityBinding.Bound support,
                String fingerprint) {
            this.prepared = prepared;
            this.owner = owner;
            this.bindings = bindings;
            this.support = support;
            this.provider = provider;
            var anchors = new HashSet<>(bindings.context().externalAnchors());
            support.metadata().symbols().stream()
                    .filter(symbol -> CssResource.SymbolKind.ANCHOR == symbol.kind())
                    .map(CssResource.Symbol::name)
                    .forEach(anchors::add);
            this.anchors = Set.copyOf(anchors);
            this.fingerprint = fingerprint;
        }

        public CssUtilityBinding.Bound support() {
            return support;
        }

        public Bindings bindings() {
            return bindings;
        }

        public Prepared prepared() {
            return prepared;
        }

        public String owner() {
            return owner;
        }

        public String fingerprint() {
            return fingerprint;
        }

        public String json() {
            return bindingDescriptor(prepared, owner, bindings).toString();
        }

        public String compiledJson() {
            var json = envelope("compiled-provider", prepared.source());
            json.addProperty("owner", owner);
            json.addProperty("fingerprint", fingerprint);
            json.add("provider", provider.json());
            json.add("support", new Gson().toJsonTree(support));
            return json.toString();
        }
    }

    private static JsonObject bindingDescriptor(Prepared prepared, String owner, Bindings bindings) {
        var json = envelope("checked", prepared.source());
        json.addProperty("owner", owner);
        json.add("bindings", JsonParser.parseString(bindings.context().json()));
        json.add("exportedIds", array(bindings.exportedIds()));
        json.add("exportedAnimations", array(bindings.exportedAnimations()));
        var classes = new JsonArray();
        bindings.externalClasses().stream().sorted().forEach(classes::add);
        json.add("externalClasses", classes);
        var stability = new JsonObject();
        stability.addProperty("all", bindings.stability().all());
        var symbols = new JsonArray();
        bindings.stability().symbols().stream()
                .sorted(Comparator.comparing(CssResource.SymbolId::id))
                .forEach(symbol -> symbols.add(symbol.json()));
        stability.add("symbols", symbols);
        json.add("stability", stability);
        return json;
    }

    public static boolean nativeSource(String text) {
        int offset = 0;
        while (offset < text.length()) {
            if (Character.isWhitespace(text.charAt(offset))) {
                offset++;
            } else if (text.startsWith("/*", offset)) {
                int end = text.indexOf("*/", offset + 2);
                if (end < 0) {
                    return false;
                }
                offset = end + 2;
            } else {
                break;
            }
        }
        return text.substring(offset).matches("(?s)^@utility-rules(?:\\s|/\\*.*?\\*/)*;.*");
    }

    public static Prepared prepare(Source source) {
        var locations = new Locations(source);
        try {
            var prepared = new Prepared(new RuleLibrary(source, locations));
            validateTemplates(prepared);
            return prepared;
        } catch (RuleSyntax.Syntax e) {
            throw new Failure(new Diagnostic(
                    "U_CANDIDATE_SYNTAX".equals(e.code) ? "U_SYNTAX" : e.code,
                    String.valueOf(e.getMessage()),
                    origin(locations, Math.min(e.offset, source.text().length())),
                    e.related.stream().map(offset -> origin(locations, offset)).toList(),
                    Map.of()));
        } catch (CssSyntax.InvalidCss e) {
            String message = String.valueOf(e.getMessage());
            String code = message.startsWith("U_") && message.contains(":")
                    ? message.substring(0, message.indexOf(':'))
                    : "U_SYNTAX";
            throw failure(locations, code, message, e.offset());
        }
    }

    public static Prepared readPrepared(String json) {
        try {
            var value = descriptor(json, "prepared");
            var source = readSource(value);
            var prepared = new Prepared(RuleLibrary.read(
                    source, new Locations(source), Objects.requireNonNull(value.getAsJsonObject("model"))));
            stringField(value, "sourceDigest");
            if (!prepared.sourceDigest.equals(value.get("sourceDigest").getAsString())) {
                throw new IllegalArgumentException("Prepared rule model differs from its source");
            }
            return prepared;
        } catch (Failure e) {
            throw e;
        } catch (RuntimeException e) {
            throw invalidDescriptor(e);
        }
    }

    public static Checked bind(Prepared prepared, String owner, Bindings bindings) {
        if (owner.isBlank()) {
            throw new IllegalArgumentException("Provider owner is required");
        }
        var rules = prepared.rules;
        var output = prototypes(prepared, true);
        try {
            int boundary = supportCss(prepared).length();
            var compilation = CssUtilityBinding.prepare(
                    output,
                    owner,
                    bindings.exportedIds(),
                    bindings.exportedAnimations(),
                    probeContext(prepared, bindings.context()),
                    boundary,
                    (syntax, sheet) ->
                            RuleAnchors.check(syntax, sheet, bindings.context().externalAnchors()));
            var provider = compilation.provider();
            var resolved = stability(compilation.bound(), bindings.stability());
            for (var group : rules.tokens.values()) {
                for (var token : group.values().entrySet()) {
                    try {
                        CssUtilityBinding.checkValue(token.getValue(), resolved.metadata(), bindings.context());
                    } catch (IllegalArgumentException e) {
                        var diagnostic = bindingFailure(rules.locations, e).diagnostic();
                        throw RuleLibrary.error(
                                diagnostic.code(),
                                diagnostic.message(),
                                Objects.requireNonNull(group.offsets().get(token.getKey())));
                    }
                }
            }
            var checked = new Checked(
                    prepared,
                    owner,
                    bindings,
                    provider,
                    resolved.project(0, resolved.boundary()),
                    providerFingerprint(prepared, owner, bindings));
            var selectors = new LinkedHashSet<String>();
            for (var rule : rules.utilities) {
                templateHooks(selectors, rule.body(), rule.parameter(), RuleLibrary.sample(rule.type()));
            }
            for (var rule : rules.variants) {
                templateHooks(selectors, rule.body(), rule.parameter(), RuleLibrary.sample(rule.type()));
            }
            hooks(checked, String.join("\n", selectors));
            return checked;
        } catch (RuleSyntax.Syntax e) {
            throw failure(rules.locations, e.code, String.valueOf(e.getMessage()), e.offset);
        } catch (CssSyntax.InvalidCss e) {
            throw mappedFailure(rules.locations, output, e);
        } catch (IllegalArgumentException e) {
            throw bindingFailure(rules.locations, e);
        }
    }

    private static String providerFingerprint(Prepared prepared, String owner, Bindings bindings) {
        var identity = bindingDescriptor(prepared, owner, bindings);
        identity.remove("sourceMap");
        return digest(identity.toString());
    }

    public static Checked readCompiled(
            Prepared prepared, String owner, Bindings bindings, boolean sourceMapKnown, String json) {
        try {
            var value = descriptor(json, "compiled-provider");
            var published = readSource(value);
            String fingerprint = providerFingerprint(prepared, owner, bindings);
            if (!prepared.source().name().equals(published.name())
                    || !prepared.source().text().equals(published.text())
                    || !owner.equals(value.get("owner").getAsString())
                    || !fingerprint.equals(value.get("fingerprint").getAsString())
                    || sourceMapKnown && !sameSourceMap(prepared.source().sourceMap(), published.sourceMap())) {
                throw new IllegalArgumentException(
                        "Compiled utility provider differs from source or bindings: " + owner);
            }
            if (!prepared.source().sourceMap().equals(published.sourceMap())) {
                // Inline header annotations retain rule text; the snapshot carries its authored Java origins.
                prepared = new Prepared(RuleLibrary.read(published, new Locations(published), prepared.rules.json()));
            }
            var provider = CssUtilityBinding.restore(
                    owner,
                    bindings.exportedIds(),
                    bindings.exportedAnimations(),
                    probeContext(prepared, bindings.context()),
                    value.getAsJsonObject("provider"));
            var support =
                    Objects.requireNonNull(new Gson().fromJson(value.get("support"), CssUtilityBinding.Bound.class));
            if (!owner.equals(support.metadata().owner())) {
                throw new IllegalArgumentException("Compiled utility support owner differs: " + owner);
            }
            return new Checked(prepared, owner, bindings, provider, support, fingerprint);
        } catch (Failure e) {
            throw e;
        } catch (RuntimeException e) {
            throw invalidDescriptor(e);
        }
    }

    public static void verifyChecked(Checked checked, String json) {
        if (checked.json().equals(json)) {
            return;
        }
        var published = readChecked(json);
        if (!checked.fingerprint().equals(published.fingerprint())
                || !sameSourceMap(
                        checked.prepared().source().sourceMap(),
                        published.prepared().source().sourceMap())) {
            throw new IllegalArgumentException(
                    "Native utility descriptor differs from compiled provider: " + checked.owner());
        }
    }

    private static boolean sameSourceMap(String first, String second) {
        return first.equals(second)
                || !first.isEmpty()
                        && !second.isEmpty()
                        && JsonParser.parseString(first).equals(JsonParser.parseString(second));
    }

    public static Checked readChecked(String json) {
        try {
            return checkedDescriptor(json);
        } catch (Failure e) {
            throw e;
        } catch (RuntimeException e) {
            throw invalidDescriptor(e);
        }
    }

    private static Checked checkedDescriptor(String json) {
        var value = descriptor(json, "checked");
        var classes = new HashSet<String>();
        value.getAsJsonArray("externalClasses").forEach(item -> classes.add(item.getAsString()));
        return bind(
                prepare(readSource(value)),
                value.get("owner").getAsString(),
                new Bindings(
                        classes,
                        CssUtilityBinding.Context.read(value.get("bindings").toString()),
                        strings(value, "exportedIds"),
                        strings(value, "exportedAnimations"),
                        new Stability(
                                value.getAsJsonObject("stability").get("all").getAsBoolean(),
                                value.getAsJsonObject("stability").getAsJsonArray("symbols").asList().stream()
                                        .map(item -> CssResource.SymbolId.read(item.getAsJsonObject()))
                                        .collect(Collectors.toSet()))));
    }

    public static List<String> candidates(String text) {
        var result = List.of(text.split("[ \\t\\n\\r\\f]+", -1));
        return result.stream().filter(candidate -> !candidate.isEmpty()).toList();
    }

    public static Batch expand(Checked checked, List<String> candidates) {
        var output = new ArrayList<Expansion>();
        var problems = new ArrayList<Diagnostic>();
        var seen = new HashSet<String>();
        for (var candidate : candidates) {
            try {
                if (candidate.isEmpty()
                        || candidate.chars().anyMatch(c -> " \t\n\r\f".indexOf(c) >= 0)
                        || !seen.add(candidate)) {
                    throw RuleLibrary.error(
                            "U_CANDIDATE_SYNTAX",
                            "Empty, duplicate or whitespace-containing candidate " + candidate,
                            0);
                }
                if (RuleSyntax.split(candidate, '!').size() > 1) {
                    throw RuleLibrary.error(
                            "U_IMPORTANT", "Important utility modifiers are unsupported", candidate.indexOf('!'));
                }
                output.add(expansion(checked, candidate));
            } catch (Failure e) {
                problems.add(e.diagnostic());
            } catch (RuleSyntax.Syntax e) {
                var related = origin(
                        checked.prepared.rules.locations,
                        Math.min(e.offset, checked.prepared.source().text().length()));
                problems.add(new Diagnostic(
                        e.code,
                        String.valueOf(e.getMessage()),
                        origin(
                                new Source("<candidate>", candidate),
                                Math.max(0, Math.min(e.offset, candidate.length()))),
                        e.offset > candidate.length() ? List.of(related) : List.of(),
                        Map.of("candidate", candidate, "provider", checked.owner)));
            } catch (CssSyntax.InvalidCss e) {
                problems.add(new Diagnostic(
                        "U_VALUE_TYPE",
                        String.valueOf(e.getMessage()),
                        origin(new Source("<candidate>", candidate), 0),
                        List.of(),
                        Map.of("candidate", candidate)));
            }
        }
        output.sort(Comparator.comparing(Expansion::orderKey));
        return new Batch(output, problems);
    }

    /** All templates, with representative typed holes, for provider-wide CSS binding checks. */
    public static String validationCss(Prepared prepared) {
        return validationOutput(prepared).css();
    }

    private static SourceMap.Writer validationOutput(Prepared prepared) {
        return prototypes(prepared, false);
    }

    private static CssUtilityBinding.Context probeContext(Prepared prepared, CssUtilityBinding.Context context) {
        var external = new HashSet<>(context.externalProperties());
        external.add(prepared.probeProperty);
        return new CssUtilityBinding.Context(
                external,
                context.externalAnimations(),
                context.externalFonts(),
                context.externalContainers(),
                context.externalAnchors(),
                context.imports(),
                context.properties(),
                context.ids(),
                context.assets(),
                context.fonts(),
                context.includes());
    }

    private static SourceMap.Writer prototypes(Prepared prepared, boolean binding) {
        var writer = new SourceMap.Writer();
        var rules = prepared.rules;
        raw(rules, rules.support, writer);
        for (boolean variant : List.of(false, true)) {
            for (var rule : variant ? rules.variants : rules.utilities) {
                var body = binding
                        ? browserHoles(prepared, rule, rule.body())
                        : substitute(rule.body(), rule.parameter(), RuleLibrary.sample(rule.type()));
                probeBody(rules, rule, body, variant, writer);
                for (var argument : rule.arguments()) {
                    if ("tokens".equals(argument.kind())) {
                        var group = Objects.requireNonNull(rules.tokens.get(argument.name()));
                        for (var token : group.values().entrySet()) {
                            String resolved = "an+b".equals(rule.type())
                                    ? token.getValue().toLowerCase(Locale.ROOT).replaceAll("\\s+", "")
                                    : token.getValue();
                            var resolvedBody = substitute(rule.body(), rule.parameter(), resolved);
                            probeBody(
                                    rules,
                                    rule,
                                    at(
                                            resolvedBody,
                                            Objects.requireNonNull(
                                                    group.offsets().get(token.getKey()))),
                                    variant,
                                    writer);
                        }
                    }
                }
            }
        }
        return writer;
    }

    private static List<RuleSyntax.Node> at(List<RuleSyntax.Node> nodes, int offset) {
        return nodes.stream()
                .map(node -> new RuleSyntax.Node(node.head(), at(node.children(), offset), offset, node.block()))
                .toList();
    }

    private static List<RuleSyntax.Node> browserHoles(
            Prepared prepared, RuleLibrary.Rule rule, List<RuleSyntax.Node> nodes) {
        if (!rule.family()) {
            return nodes;
        }
        var result = new ArrayList<RuleSyntax.Node>();
        for (var node : nodes) {
            String value = "an+b".equals(rule.type()) ? "1" : "var(--" + prepared.probeProperty + ")";
            if ("string".equals(rule.type())
                    && RuleSyntax.functions(node.head()).stream()
                            .anyMatch(function -> "url".equals(function.name())
                                    && RuleSyntax.functions(function.arguments()).stream()
                                            .anyMatch(hole -> "param".equals(hole.name())))) {
                value = "'https://react4j.invalid/utility-probe'";
            }
            result.add(new RuleSyntax.Node(
                    RuleSyntax.substitute(node.head(), rule.parameter(), value),
                    browserHoles(prepared, rule, node.children()),
                    node.offset(),
                    node.block()));
        }
        return List.copyOf(result);
    }

    private static void probeBody(
            RuleLibrary rules,
            RuleLibrary.Rule rule,
            List<RuleSyntax.Node> body,
            boolean variant,
            SourceMap.Writer writer) {
        render(
                rules,
                variant ? slot(body, List.of(new RuleSyntax.Node("x: 0", List.of(), rule.offset(), false))) : body,
                ".probe",
                writer);
    }

    public static String supportCss(Prepared prepared) {
        var writer = new SourceMap.Writer();
        raw(prepared.rules, prepared.rules.support, writer);
        return writer.css();
    }

    private static Expansion expansion(Checked checked, String candidate) {
        var rules = checked.prepared.rules;
        var pieces = RuleSyntax.split(candidate, ':');
        if (pieces.stream().anyMatch(part -> part.text().isEmpty())) {
            throw RuleLibrary.error("U_CANDIDATE_SYNTAX", "Empty candidate segment", 0);
        }
        var utility = match(checked, candidate, pieces.get(pieces.size() - 1), false);
        var body = resolvedBody(checked, candidate, pieces.get(pieces.size() - 1), utility, false);
        var trace = new ArrayList<Trace>();
        trace.add(trace(rules, utility));
        var ranks = new ArrayList<String>();
        for (int i = pieces.size() - 2; i >= 0; i--) {
            String piece = pieces.get(i).text();
            if (piece.startsWith("[") && piece.endsWith("]")) {
                String selector = RuleSyntax.decode(piece.substring(1, piece.length() - 1));
                try {
                    RuleLibrary.selector(selector, pieces.get(i).offset());
                    hooks(checked, RuleSyntax.guard(selector, ":root") + " {x:0;}");
                } catch (RuleSyntax.Syntax e) {
                    throw candidateFailure(checked, candidate, pieces.get(i), e, null, true);
                }
                body = List.of(
                        new RuleSyntax.Node(selector, body, utility.rule().offset(), true));
                ranks.add(0, rank(rules.variants.size()) + ":" + spellingKey(selector) + "\u0000");
            } else {
                var variant = match(checked, candidate, pieces.get(i), true);
                body = slot(resolvedBody(checked, candidate, pieces.get(i), variant, true), body);
                trace.add(0, trace(rules, variant));
                ranks.add(0, rank(variant.rule().rank()));
            }
        }
        String className = CssIdentity.root(checked.owner) + "--class-" + CssIdentity.encode(candidate);
        var writer = new SourceMap.Writer();
        render(rules, body, "." + className, writer);
        // Static hooks were checked at bind; arbitrary selector hooks were checked before composition.
        CssUtilityBinding.Bound fragment;
        try {
            fragment = stability(
                    checked.provider.bind(
                            writer,
                            Map.of(candidate, className),
                            (syntax, sheet) -> RuleAnchors.check(syntax, sheet, checked.anchors)),
                    checked.bindings.stability());
        } catch (IllegalArgumentException e) {
            var failure = bindingFailure(rules.locations, e);
            throw candidateFailure(
                    checked,
                    candidate,
                    pieces.get(pieces.size() - 1),
                    RuleLibrary.error(
                            failure.diagnostic().code(),
                            failure.diagnostic().message(),
                            utility.rule().offset()),
                    utility.rule(),
                    false);
        }
        String order = rank(pieces.size() - 1)
                + String.join("", ranks)
                + rank(utility.rule().rank())
                + spellingKey(candidate);
        return new Expansion(
                candidate,
                className,
                order,
                fragment.css(),
                fragment.sourceMap(),
                trace,
                fragment.metadata().withFingerprint(checked.fingerprint()));
    }

    private static List<RuleSyntax.Node> resolvedBody(
            Checked checked, String candidate, RuleSyntax.Part part, RuleLibrary.Match match, boolean variant) {
        var body = substitute(match.rule().body(), match.rule().parameter(), match.value());
        try {
            conditions(body);
        } catch (RuleSyntax.Syntax e) {
            throw candidateFailure(checked, candidate, part, e, match.rule(), variant);
        }
        return body;
    }

    private static void conditions(List<RuleSyntax.Node> nodes) {
        for (var node : nodes) {
            if (node.head().startsWith("@container ")) {
                RuleConditions.check(node.head().substring(11).trim(), "", node.offset());
            }
            conditions(node.children());
        }
    }

    private static RuleLibrary.Match match(Checked checked, String candidate, RuleSyntax.Part part, boolean variant) {
        var rules = checked.prepared.rules;
        var definitions = variant ? rules.variants : rules.utilities;
        try {
            return rules.match(definitions, part.text(), variant);
        } catch (RuleSyntax.Syntax e) {
            throw candidateFailure(checked, candidate, part, e, RuleLibrary.longest(definitions, part.text()), variant);
        }
    }

    private static Failure candidateFailure(
            Checked checked,
            String candidate,
            RuleSyntax.Part part,
            RuleSyntax.Syntax error,
            RuleLibrary.@Nullable Rule rule,
            boolean variant) {
        var facts = new LinkedHashMap<String, String>();
        facts.put("candidate", candidate);
        facts.put("provider", checked.owner);
        facts.put("requestOffset", String.valueOf(part.offset()));
        int first = part.offset();
        int end = Math.min(candidate.length(), first + part.text().length());
        var related = new ArrayList<Origin>();
        if (null != rule) {
            facts.put("rule", rule.name());
            facts.put("expectedType", "<" + rule.type() + ">");
            facts.put(
                    "sources",
                    rule.arguments().stream()
                            .map(argument -> argument.kind() + "(" + argument.name() + ")")
                            .collect(Collectors.joining(" | ")));
            facts.put("interval", rule.interval());
            related.add(origin(checked.prepared.rules.locations, rule.offset()));
            first += rule.prefix().length();
            String payload = part.text().substring(rule.prefix().length());
            if (payload.startsWith("[") && payload.endsWith("]")) {
                first++;
                end--;
                payload = RuleSyntax.decode(payload.substring(1, payload.length() - 1));
            }
            facts.put("payload", payload);
            var keys = rule.arguments().stream()
                    .filter(argument -> "tokens".equals(argument.kind()))
                    .flatMap(
                            argument -> Objects.requireNonNull(checked.prepared.rules.tokens.get(argument.name()))
                                    .values()
                                    .keySet()
                                    .stream())
                    .toList();
            if (!keys.isEmpty()) {
                facts.put("allowedTokens", String.join(", ", keys));
            }
        } else if (part.text().startsWith("[") && part.text().endsWith("]")) {
            first++;
            end--;
            facts.put(
                    "payload",
                    RuleSyntax.decode(part.text().substring(1, part.text().length() - 1)));
        } else {
            var definitions = variant ? checked.prepared.rules.variants : checked.prepared.rules.utilities;
            var suggestions = definitions.stream()
                    .filter(definition ->
                            distance(part.text(), definition.family() ? definition.prefix() : definition.name()) <= 2)
                    .sorted(Comparator.comparingInt(definition ->
                            distance(part.text(), definition.family() ? definition.prefix() : definition.name())))
                    .limit(3)
                    .toList();
            if (!suggestions.isEmpty()) {
                facts.put(
                        "suggestions",
                        suggestions.stream().map(RuleLibrary.Rule::name).collect(Collectors.joining(", ")));
                facts.put("suggestedTemplate", template(checked.prepared.rules, suggestions.get(0)));
            }
        }
        facts.put("payloadOffset", String.valueOf(first));
        facts.put("payloadEnd", String.valueOf(end));
        var point = origin(new Source("<candidate>", candidate), first);
        return new Failure(new Diagnostic(
                error.code,
                String.valueOf(error.getMessage()),
                new Origin(point.source(), point.start(), Math.max(point.start(), end), point.line(), point.column()),
                related,
                facts));
    }

    private static int distance(String left, String right) {
        if (Math.abs(left.length() - right.length()) > 2) {
            return 3;
        }
        int[] previous = new int[right.length() + 1];
        for (int j = 0; j < previous.length; j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= left.length(); i++) {
            int[] next = new int[previous.length];
            next[0] = i;
            for (int j = 1; j < next.length; j++) {
                next[j] = Math.min(
                        Math.min(next[j - 1] + 1, previous[j] + 1),
                        previous[j - 1] + (left.charAt(i - 1) == right.charAt(j - 1) ? 0 : 1));
            }
            previous = next;
        }
        return previous[right.length()];
    }

    private static List<Origin> tokenOrigins(RuleLibrary rules, RuleLibrary.Match match) {
        if (!match.source().startsWith("token:")) {
            return List.of();
        }
        String[] parts = match.source().split(":");
        return List.of(origin(
                rules.locations,
                Objects.requireNonNull(Objects.requireNonNull(rules.tokens.get(parts[1]))
                        .offsets()
                        .get(parts[2]))));
    }

    private static String template(RuleLibrary rules, RuleLibrary.Rule rule) {
        var writer = new SourceMap.Writer();
        raw(rules, rule.body(), writer);
        return writer.css();
    }

    private static CssUtilityBinding.Bound stability(CssUtilityBinding.Bound bound, Stability stability) {
        var resource = bound.metadata();
        var known = resource.symbols().stream()
                .map(symbol -> new CssResource.SymbolId(resource.owner(), symbol.kind(), symbol.name()))
                .collect(Collectors.toSet());
        if (!known.containsAll(stability.symbols())) {
            throw new IllegalArgumentException("Unknown or imported stable utility symbol");
        }
        var symbols = resource.symbols().stream()
                .map(symbol -> new CssResource.Symbol(
                        symbol.kind(),
                        symbol.name(),
                        symbol.value(),
                        symbol.stable()
                                || stability.all()
                                || stability
                                        .symbols()
                                        .contains(new CssResource.SymbolId(
                                                resource.owner(), symbol.kind(), symbol.name()))))
                .toList();
        var metadata = new CssResource(
                resource.owner(),
                resource.kind(),
                resource.dependencies(),
                resource.includes(),
                resource.implementation(),
                resource.bindings(),
                symbols,
                resource.occurrences(),
                resource.fontUses(),
                resource.fingerprint());
        return new CssUtilityBinding.Bound(bound.css(), bound.sourceMap(), metadata, bound.boundary());
    }

    private static String spellingKey(String text) {
        return text.codePoints()
                .mapToObj(value -> String.format(Locale.ROOT, "%06x", value))
                .collect(Collectors.joining());
    }

    private static String rank(int value) {
        return String.format(Locale.ROOT, "%08x", value);
    }

    private static Trace trace(RuleLibrary rules, RuleLibrary.Match match) {
        return new Trace(
                match.rule().name(),
                match.source(),
                match.value(),
                origin(rules.locations, match.rule().offset()),
                tokenOrigins(rules, match),
                RuleBounds.check(match.rule().type(), match.rule().interval(), match.value()));
    }

    private static List<RuleSyntax.Node> substitute(List<RuleSyntax.Node> nodes, String parameter, String value) {
        if (parameter.isEmpty()) {
            return nodes;
        }
        return nodes.stream()
                .map(node -> new RuleSyntax.Node(
                        RuleSyntax.substitute(node.head(), parameter, value),
                        substitute(node.children(), parameter, value),
                        node.offset(),
                        node.block()))
                .toList();
    }

    private static List<RuleSyntax.Node> slot(List<RuleSyntax.Node> nodes, List<RuleSyntax.Node> value) {
        var result = new ArrayList<RuleSyntax.Node>();
        for (var node : nodes) {
            if (!node.block() && "@slot".equals(RuleSyntax.clean(node.head()))) {
                result.addAll(value);
            } else {
                result.add(new RuleSyntax.Node(node.head(), slot(node.children(), value), node.offset(), node.block()));
            }
        }
        return List.copyOf(result);
    }

    private static void render(
            RuleLibrary rules, List<RuleSyntax.Node> nodes, String selector, SourceMap.Writer writer) {
        int index = 0;
        while (index < nodes.size()) {
            var node = nodes.get(index);
            var location = rules.locations.location(node.offset());
            if (node.block()) {
                if (node.head().startsWith("@")) {
                    writer.append(node.head() + " {\n", location);
                    render(rules, node.children(), selector, writer);
                    writer.append("}\n", location);
                } else {
                    render(rules, node.children(), RuleSyntax.guard(node.head(), selector), writer);
                }
                index++;
            } else {
                writer.append(selector + " {\n", location);
                do {
                    var declaration = nodes.get(index++);
                    writer.append(declaration.head() + ";\n", rules.locations.location(declaration.offset()));
                } while (index < nodes.size() && !nodes.get(index).block());
                writer.append("}\n", location);
            }
        }
    }

    private static void raw(RuleLibrary rules, List<RuleSyntax.Node> nodes, SourceMap.Writer writer) {
        for (var node : nodes) {
            writer.append(node.head() + (node.block() ? " {\n" : ";\n"), rules.locations.location(node.offset()));
            if (node.block()) {
                raw(rules, node.children(), writer);
                writer.append("}\n", rules.locations.location(node.offset()));
            }
        }
    }

    private static void validateTemplates(Prepared prepared) {
        var writer = validationOutput(prepared);
        try {
            RuleAnchors.check(writer.css(), Set.of());
        } catch (CssSyntax.InvalidCss e) {
            throw mappedFailure(prepared.rules.locations, writer, e);
        }
    }

    private static void templateHooks(
            Set<String> selectors, List<RuleSyntax.Node> nodes, String parameter, String value) {
        for (var node : nodes) {
            if (node.block() && !node.head().startsWith("@")) {
                selectors.add(
                        RuleSyntax.guard(RuleSyntax.substitute(node.head(), parameter, value), ":root") + " {x:0;}");
            }
            templateHooks(selectors, node.children(), parameter, value);
        }
    }

    private static void hooks(Checked checked, String css) {
        for (var token : CssTokens.read(css)) {
            if (CssResource.SymbolKind.CLASS == token.kind()) {
                String name = token.name();
                if (!checked.bindings.externalClasses().contains(name)) {
                    throw RuleLibrary.error("U_EXTERNAL_CLASS", "Declare externalClasses hook " + name, 0);
                }
            }
        }
    }

    private static List<Description> descriptions(RuleLibrary rules, List<RuleLibrary.Rule> definitions) {
        return definitions.stream()
                .map(rule -> new Description(
                        rule.name(),
                        rule.type(),
                        rule.arguments().stream()
                                .map(argument -> argument.kind() + "(" + argument.name() + ")")
                                .toList(),
                        rule.interval(),
                        template(rules, rule),
                        origin(rules.locations, rule.offset())))
                .toList();
    }

    private static JsonObject envelope(String kind, Source source) {
        var json = new JsonObject();
        json.addProperty("version", version(kind));
        json.addProperty("kind", kind);
        json.addProperty("source", source.name());
        json.addProperty("text", source.text());
        json.addProperty("sourceMap", source.sourceMap());
        return json;
    }

    private static JsonArray array(Set<String> values) {
        var array = new JsonArray();
        values.stream().sorted().forEach(array::add);
        return array;
    }

    private static Set<String> strings(JsonObject value, String key) {
        var values = new HashSet<String>();
        value.getAsJsonArray(key).forEach(item -> values.add(item.getAsString()));
        return Set.copyOf(values);
    }

    private static Source readSource(JsonObject value) {
        return new Source(
                value.get("source").getAsString(),
                value.get("text").getAsString(),
                value.get("sourceMap").getAsString());
    }

    private static Failure mappedFailure(Locations locations, SourceMap.Writer writer, CssSyntax.InvalidCss error) {
        var location = SourceMap.location(
                writer.css(),
                JsonParser.parseString(writer.map("utility.css")).getAsJsonObject(),
                Math.min(writer.css().length(), error.offset()));
        var failure = bindingFailure(locations, error);
        if (null == location) {
            return failure;
        }
        int offset = originalOffset(location);
        return new Failure(new Diagnostic(
                failure.diagnostic().code(),
                failure.diagnostic().message(),
                new Origin(
                        location.source(),
                        offset,
                        Math.min(offset + 1, location.content().length()),
                        location.line(),
                        location.column()),
                List.of(),
                Map.of()));
    }

    private static Failure bindingFailure(Locations locations, IllegalArgumentException error) {
        String message = String.valueOf(error.getMessage());
        String code = message.startsWith("U_") && message.contains(":")
                ? message.substring(0, message.indexOf(':'))
                : message.contains("asset") || message.contains("URL")
                        ? "U_ASSET_REFERENCE"
                        : message.contains("container") ? "U_CONTAINER_NAME" : "U_BINDING";
        if (message.startsWith(code + ":")) {
            message = message.substring(code.length() + 1).stripLeading();
        }
        return failure(locations, code, message, 0);
    }

    private static JsonObject descriptor(String json, String kind) {
        var value = JsonParser.parseString(json).getAsJsonObject();
        var version = value.get("version");
        if (null == version
                || !version.isJsonPrimitive()
                || !version.getAsJsonPrimitive().isNumber()
                || 0 != version.getAsBigDecimal().compareTo(BigDecimal.valueOf(version(kind)))) {
            throw new IllegalArgumentException("Unsupported utility language descriptor version");
        }
        for (String field : List.of("kind", "source", "text", "sourceMap")) {
            stringField(value, field);
        }
        if (!kind.equals(value.get("kind").getAsString())) {
            throw new IllegalArgumentException("Unsupported utility language descriptor kind; expected " + kind);
        }
        if ("checked".equals(kind)) {
            stringField(value, "owner");
            var stability = value.get("stability");
            if (null == stability
                    || !stability.isJsonObject()
                    || !stability.getAsJsonObject().has("all")
                    || !stability.getAsJsonObject().get("all").isJsonPrimitive()
                    || !stability
                            .getAsJsonObject()
                            .get("all")
                            .getAsJsonPrimitive()
                            .isBoolean()
                    || !stability.getAsJsonObject().has("symbols")
                    || !stability.getAsJsonObject().get("symbols").isJsonArray()) {
                throw new IllegalArgumentException("Expected stability policy");
            }
            for (String field : List.of("externalClasses", "exportedIds", "exportedAnimations")) {
                arrayField(value, field);
            }
            var bindings = value.get("bindings");
            if (null == bindings || !bindings.isJsonObject()) {
                throw new IllegalArgumentException("Missing bindings object");
            }
            var context = bindings.getAsJsonObject();
            for (String field : List.of(
                    "externalProperties",
                    "externalAnimations",
                    "externalFonts",
                    "externalContainers",
                    "externalAnchors",
                    "includes")) {
                arrayField(context, field);
            }
            for (String field : List.of("imports", "properties", "ids", "assets", "fonts")) {
                if (!context.has(field) || !context.get(field).isJsonObject()) {
                    throw new IllegalArgumentException("Expected binding object " + field);
                }
            }
        }
        return value;
    }

    private static void stringField(JsonObject value, String field) {
        if (!value.has(field)
                || !value.get(field).isJsonPrimitive()
                || !value.get(field).getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Expected string field " + field);
        }
    }

    private static void arrayField(JsonObject value, String field) {
        if (!value.has(field)
                || !value.get(field).isJsonArray()
                || value.getAsJsonArray(field).asList().stream()
                        .anyMatch(item -> !item.isJsonPrimitive()
                                || !item.getAsJsonPrimitive().isString())) {
            throw new IllegalArgumentException("Expected string array " + field);
        }
    }

    private static IllegalArgumentException invalidDescriptor(RuntimeException error) {
        return new IllegalArgumentException(
                "Invalid utility language descriptor: " + String.valueOf(error.getMessage()), error);
    }

    private static String digest(String value) {
        try {
            return HexFormat.of()
                    .formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }

    private static Failure failure(Locations locations, String code, String message, int offset) {
        return new Failure(new Diagnostic(
                code,
                message,
                origin(
                        locations,
                        Math.max(0, Math.min(offset, locations.source.text().length()))),
                List.of(),
                Map.of()));
    }

    private static Origin origin(Source source, int offset) {
        return origin(new Locations(source), offset);
    }

    private static Origin origin(Locations locations, int offset) {
        var location = locations.location(offset);
        int start = originalOffset(location);
        return new Origin(
                location.source(),
                start,
                Math.min(start + 1, location.content().length()),
                location.line(),
                location.column());
    }

    private static int originalOffset(SourceMap.Location location) {
        int start = 0;
        for (int line = 0; line < location.line() && start < location.content().length(); line++) {
            int next = location.content().indexOf('\n', start);
            start = next < 0 ? location.content().length() : next + 1;
        }
        return Math.min(location.content().length(), start + location.column());
    }
}
