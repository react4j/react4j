package react4j.dom;

import org.jspecify.annotations.NullMarked;

/** Expected lifecycle traces from React 16.6's MIT-licensed error boundary tests. */
@NullMarked
final class ErrorBoundaryTraces {
    private ErrorBoundaryTraces() {}

    static String expected(int scenario, int assertion) {
        return switch (scenario + "." + assertion) {
            case "10.1",
                    "11.1",
                    "12.1",
                    "13.1",
                    "15.1",
                    "17.1",
                    "18.1",
                    "19.1",
                    "20.1",
                    "21.1",
                    "23.1",
                    "24.1",
                    "28.0",
                    "29.0",
                    "30.0",
                    "31.1",
                    "32.1",
                    "33.1",
                    "34.1" -> "ErrorBoundary componentWillUnmount";
            case "14.1", "22.2" -> """
                ErrorBoundary componentWillUnmount
                Error message ref is set to null
                """.trim();
            case "22.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                Child1 ref is set to [object HTMLDivElement]
                ErrorBoundary componentDidMount
                """.trim();
            case "25.1" -> """
                OuterErrorBoundary componentWillUnmount
                InnerErrorBoundary componentWillUnmount
                """.trim();
            case "26.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal constructor
                Normal componentWillMount
                Normal render
                Normal componentDidMount
                ErrorBoundary componentDidUpdate
                """.trim();
            case "26.1" -> """
                ErrorBoundary componentWillUnmount
                Normal componentWillUnmount
                """.trim();
            case "35.1" -> """
                OuterErrorBoundary componentWillUnmount
                InnerUnmountBoundary componentWillUnmount
                InnerUpdateBoundary componentWillUnmount
                """.trim();
            case "10.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                RetryErrorBoundary constructor
                RetryErrorBoundary componentWillMount
                RetryErrorBoundary render
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                RetryErrorBoundary componentDidMount
                RetryErrorBoundary componentDidCatch [!]
                ErrorBoundary componentDidMount
                RetryErrorBoundary render
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                RetryErrorBoundary componentWillUnmount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "11.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenComponentWillMountErrorBoundary constructor
                BrokenComponentWillMountErrorBoundary componentWillMount [!]
                ErrorBoundary componentDidMount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "12.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenRenderErrorBoundary constructor
                BrokenRenderErrorBoundary componentWillMount
                BrokenRenderErrorBoundary render success
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                BrokenRenderErrorBoundary componentDidMount
                BrokenRenderErrorBoundary componentDidCatch
                ErrorBoundary componentDidMount
                BrokenRenderErrorBoundary render error [!]
                BrokenRenderErrorBoundary componentWillUnmount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "13.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                Normal constructor
                Normal componentWillMount
                Normal render
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                Normal constructor
                Normal componentWillMount
                Normal render
                ErrorBoundary componentDidMount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "14.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                ErrorBoundary componentDidMount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                Error message ref is set to [object HTMLDivElement]
                ErrorBoundary componentDidUpdate
                """.trim();
            case "15.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                ErrorBoundary componentDidMount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "17.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                Normal2 constructor
                Normal2 componentWillMount
                Normal2 render
                BrokenConstructor constructor [!]
                Normal componentWillUnmount
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "18.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                Normal2 constructor
                Normal2 componentWillMount
                Normal2 render
                BrokenComponentWillMount constructor
                BrokenComponentWillMount componentWillMount [!]
                Normal componentWillUnmount
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "19.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                BrokenComponentWillReceiveProps componentWillReceiveProps [!]
                Normal componentWillUnmount
                BrokenComponentWillReceiveProps componentWillUnmount
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "20.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                BrokenComponentWillUpdate componentWillReceiveProps
                BrokenComponentWillUpdate componentWillUpdate [!]
                Normal componentWillUnmount
                BrokenComponentWillUpdate componentWillUnmount
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "21.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                Normal2 constructor
                Normal2 componentWillMount
                Normal2 render
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                Normal componentWillUnmount
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "22.1" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                Child1 ref is set to null
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                Error message ref is set to [object HTMLDivElement]
                ErrorBoundary componentDidUpdate
                """.trim();
            case "23.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                BrokenComponentWillUnmount componentWillReceiveProps
                BrokenComponentWillUnmount componentWillUpdate
                BrokenComponentWillUnmount render
                BrokenComponentWillUnmount componentWillUnmount [!]
                Normal componentWillUnmount
                BrokenComponentWillUnmount componentDidUpdate
                ErrorBoundary componentDidUpdate
                BrokenComponentWillUnmount componentWillUnmount [!]
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "24.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                Normal componentWillReceiveProps
                Normal componentWillUpdate
                Normal render
                BrokenComponentWillUnmount componentWillReceiveProps
                BrokenComponentWillUnmount componentWillUpdate
                BrokenComponentWillUnmount render
                BrokenComponentWillUnmount componentWillUnmount [!]
                BrokenComponentWillUnmount componentDidUpdate
                Normal componentDidUpdate
                ErrorBoundary componentDidUpdate
                Normal componentWillUnmount
                BrokenComponentWillUnmount componentWillUnmount [!]
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "25.0" -> """
                OuterErrorBoundary componentWillReceiveProps
                OuterErrorBoundary componentWillUpdate
                OuterErrorBoundary render success
                InnerErrorBoundary componentWillReceiveProps
                InnerErrorBoundary componentWillUpdate
                InnerErrorBoundary render success
                BrokenComponentWillUnmount componentWillUnmount [!]
                InnerErrorBoundary componentDidUpdate
                OuterErrorBoundary componentDidUpdate
                InnerErrorBoundary componentDidCatch
                InnerErrorBoundary componentWillUpdate
                InnerErrorBoundary render error
                InnerErrorBoundary componentDidUpdate
                """.trim();
            case "31.0" -> """
                Stateful render [!]
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "32.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenComponentWillUnmount constructor
                BrokenComponentWillUnmount componentWillMount
                BrokenComponentWillUnmount render
                Normal constructor
                Normal componentWillMount
                Normal render
                BrokenComponentDidMount constructor
                BrokenComponentDidMount componentWillMount
                BrokenComponentDidMount render
                LastChild constructor
                LastChild componentWillMount
                LastChild render
                Normal componentDidMount
                BrokenComponentWillUnmount componentDidMount
                BrokenComponentDidMount componentDidMount [!]
                LastChild componentDidMount
                ErrorBoundary componentDidMount
                BrokenComponentWillUnmount componentWillUnmount [!]
                Normal componentWillUnmount
                BrokenComponentDidMount componentWillUnmount
                LastChild componentWillUnmount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary componentDidUpdate
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "33.0" -> """
                ErrorBoundary componentWillReceiveProps
                ErrorBoundary componentWillUpdate
                ErrorBoundary render success
                BrokenComponentDidUpdate componentWillReceiveProps
                BrokenComponentDidUpdate componentWillUpdate
                BrokenComponentDidUpdate render
                BrokenComponentDidUpdate componentDidUpdate [!]
                ErrorBoundary componentDidUpdate
                BrokenComponentDidUpdate componentWillUnmount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "34.0" -> """
                ErrorBoundary constructor
                ErrorBoundary componentWillMount
                ErrorBoundary render success
                BrokenComponentDidMountErrorBoundary constructor
                BrokenComponentDidMountErrorBoundary componentWillMount
                BrokenComponentDidMountErrorBoundary render success
                BrokenComponentDidMountErrorBoundary componentDidMount [!]
                ErrorBoundary componentDidMount
                BrokenComponentDidMountErrorBoundary componentWillUnmount
                ErrorBoundary componentDidCatch
                ErrorBoundary componentWillUpdate
                ErrorBoundary render error
                ErrorBoundary componentDidUpdate
                """.trim();
            case "35.0" -> """
                OuterErrorBoundary componentWillReceiveProps
                OuterErrorBoundary componentWillUpdate
                OuterErrorBoundary render success
                InnerUnmountBoundary componentWillReceiveProps
                InnerUnmountBoundary componentWillUpdate
                InnerUnmountBoundary render success
                InnerUpdateBoundary componentWillReceiveProps
                InnerUpdateBoundary componentWillUpdate
                InnerUpdateBoundary render success
                BrokenComponentDidUpdate componentWillReceiveProps
                BrokenComponentDidUpdate componentWillUpdate
                BrokenComponentDidUpdate render
                BrokenComponentDidUpdate componentWillReceiveProps
                BrokenComponentDidUpdate componentWillUpdate
                BrokenComponentDidUpdate render
                BrokenComponentWillUnmount componentWillUnmount [!]
                BrokenComponentWillUnmount componentWillUnmount [!]
                InnerUnmountBoundary componentDidUpdate
                BrokenComponentDidUpdate componentDidUpdate [!]
                BrokenComponentDidUpdate componentDidUpdate [!]
                InnerUpdateBoundary componentDidUpdate
                OuterErrorBoundary componentDidUpdate
                BrokenComponentDidUpdate componentWillUnmount
                BrokenComponentDidUpdate componentWillUnmount
                InnerUnmountBoundary componentDidCatch
                InnerUnmountBoundary componentDidCatch
                InnerUpdateBoundary componentDidCatch
                InnerUpdateBoundary componentDidCatch
                InnerUnmountBoundary componentWillUpdate
                InnerUnmountBoundary render error
                InnerUpdateBoundary componentWillUpdate
                InnerUpdateBoundary render error
                InnerUnmountBoundary componentDidUpdate
                InnerUpdateBoundary componentDidUpdate
                """.trim();
            case "37.0" -> """
                NoopErrorBoundary constructor
                NoopErrorBoundary componentWillMount
                NoopErrorBoundary render
                BrokenRender constructor
                BrokenRender componentWillMount
                BrokenRender render [!]
                NoopErrorBoundary componentDidMount
                NoopErrorBoundary componentDidCatch
                """.trim();
            case "37.1" -> "NoopErrorBoundary componentWillUnmount";
            default -> throw new AssertionError("Missing trace " + scenario + "." + assertion);
        };
    }
}
