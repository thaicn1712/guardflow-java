package io.github.thaicn1712.guardflow;

import java.util.ArrayList;
import java.util.List;

/** Runs a sequence of synchronous {@link Validator}s against text, stopping at the first failure. */
public final class Guard {
    private final List<Validator> validators = new ArrayList<>();

    private Guard() {}

    /** Creates an empty Guard. */
    public static Guard create() {
        return new Guard();
    }

    /** Appends a Validator and returns this Guard for chaining. */
    public Guard with(Validator validator) {
        validators.add(validator);
        return this;
    }

    /** Runs every validator in order, returning the first failing outcome, or a passing outcome if all pass. */
    public ValidationOutcome check(String text) {
        for (Validator validator : validators) {
            ValidationOutcome outcome = validator.validate(text);
            if (!outcome.passed()) {
                return outcome;
            }
        }
        return ValidationOutcome.pass();
    }

    /**
     * Runs {@link #check}, and if it fails with a fix available, returns the
     * fixed text re-checked; otherwise returns the original text and outcome.
     */
    public FixResult fix(String text) {
        ValidationOutcome outcome = check(text);
        if (outcome.passed() || outcome.fixed() == null) {
            return new FixResult(text, outcome);
        }
        String fixed = outcome.fixed();
        return new FixResult(fixed, check(fixed));
    }

    public record FixResult(String text, ValidationOutcome outcome) {}
}
