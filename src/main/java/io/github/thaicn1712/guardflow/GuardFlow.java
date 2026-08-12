package io.github.thaicn1712.guardflow;

/** Static decorators wrapping a {@link Handler} with a {@link Guard} or {@link AsyncGuard} — the package's entry points. */
public final class GuardFlow {
    private GuardFlow() {}

    /**
     * Wraps next so its output is checked by guard on every call, retrying
     * up to maxAttempts times until a check passes. If no attempt passes,
     * the last attempt's output is returned rather than an exception —
     * callers that need to distinguish that case should check
     * {@link Guard#check} on the result themselves.
     */
    public static Handler withGuard(Handler next, Guard guard, int maxAttempts) {
        int attempts = Math.max(maxAttempts, 1);
        return input -> {
            String last = null;
            for (int i = 0; i < attempts; i++) {
                String output = next.run(input);
                last = output;
                if (guard.check(output).passed()) {
                    return output;
                }
            }
            return last;
        };
    }

    /** {@link #withGuard} for an {@link AsyncGuard}, propagating any exception a validator itself throws. */
    public static Handler withAsyncGuard(Handler next, AsyncGuard guard, int maxAttempts) {
        int attempts = Math.max(maxAttempts, 1);
        return input -> {
            String last = null;
            for (int i = 0; i < attempts; i++) {
                String output = next.run(input);
                last = output;
                if (guard.check(output).passed()) {
                    return output;
                }
            }
            return last;
        };
    }
}
