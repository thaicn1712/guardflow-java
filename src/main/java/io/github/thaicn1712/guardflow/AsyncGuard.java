package io.github.thaicn1712.guardflow;

import java.util.ArrayList;
import java.util.List;

/** Runs a sequence of {@link AsyncValidator}s against text, stopping at the first failure. */
public final class AsyncGuard {
    private final List<AsyncValidator> validators = new ArrayList<>();

    private AsyncGuard() {}

    /** Creates an empty AsyncGuard. */
    public static AsyncGuard create() {
        return new AsyncGuard();
    }

    /** Appends an AsyncValidator and returns this AsyncGuard for chaining. */
    public AsyncGuard with(AsyncValidator validator) {
        validators.add(validator);
        return this;
    }

    /**
     * Runs every validator in order, returning the first failing outcome, or
     * a passing outcome if all pass. Propagates a validator's own exception
     * (e.g. the network call behind it failed) rather than treating it as a
     * failing check.
     */
    public ValidationOutcome check(String text) throws Exception {
        for (AsyncValidator validator : validators) {
            ValidationOutcome outcome = validator.validate(text);
            if (!outcome.passed()) {
                return outcome;
            }
        }
        return ValidationOutcome.pass();
    }
}
