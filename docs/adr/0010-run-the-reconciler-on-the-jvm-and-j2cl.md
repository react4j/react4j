# Run the same reconciler on the JVM and J2CL

A developer stepping through an interrupted render on the JVM must see the same work loop that processes updates in the browser. The in-memory test host supplies a deterministic clock, host mutations or persistent snapshots, and a timing reporter. The DOM host supplies browser operations. Both run the same child matching, Fiber updates and commit passes.

The browser represents React elements, callbacks and refs as JavaScript values. Shared classes isolate the operations that depend on this representation, including invoking a JavaScript function with a receiver. Each class delegates to a nested provider: the base supplies JavaScript behavior, and the child supplies JVM overrides and state marked `@GwtIncompatible`. J2CL strips those declarations so the child inherits the browser implementation. The JVM provider can call a plain Java fixture component. Generated application views, raw JavaScript records and extension interoperability retain browser coverage. The supported consumer API remains the React4j component and DOM API.

The binary and source archives use the same authored classes. The managed IDE project selects the JVM targets for shared packages.

See [native node representation](0008-preserve-native-renderables.md) and the [isolated test commands and upstream assertion mappings](../../tools/verification/runtime/upstream/README.md).
