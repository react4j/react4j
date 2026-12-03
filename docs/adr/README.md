# Architecture decisions

* [Preserve symbolic style values through Closure optimization](0001-css-symbol-liveness.md)
  0001: Retain compiler-only style identities through optimization and lower them after reachability analysis.
* [Bundle CSS variants from one link](0002-css-variant-bundling.md)
  0002: Share a complete JavaScript link, liveness report and name table between independently rooted CSS variants.
* [Finalize asset URLs after linking](0003-finalize-asset-urls-after-linking.md)
  0003: Keep checked asset declarations independent of bytes and finalize retained URLs after linking.
* [Compile declarative utility rules on the JVM](0005-compile-declarative-utility-rules-on-jvm.md)
  0005: Keep the declarative rule language behind a narrow JVM interface without another authoring schema or generator.
* [Publish checked utility expansions](0006-publish-checked-utility-expansions.md)
  0006: Publish checked provider descriptors and generic contributions for explicitly requested candidates.
* [Preserve lifecycle registration order across overrides](0007-preserve-lifecycle-registration-order.md)
  0007: Let the first registration fix callback position while overrides control participation.
* [Preserve native nodes through a renderable union](0008-preserve-native-renderables.md)
  0008: Use a native renderable marker and finish ordinary builders at typed composition boundaries.
* [Publish compiled native provider bindings](0009-publish-compiled-native-provider-bindings.md)
  0009: Export producer-checked binding state separately from Java headers and rebuild consumer name analysis.
* [Run the same reconciler on the JVM and J2CL](0010-run-the-reconciler-on-the-jvm-and-j2cl.md)
  0010: Exercise the browser work loop on the JVM with an in-memory host.
