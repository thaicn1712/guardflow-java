package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;

/**
 * Never fails outright — it always reports a fix, offering text truncated to
 * {@code max} code points when the input is longer than that. Combine with
 * {@link io.github.thaicn1712.guardflow.Guard#fix} to silently shorten
 * instead of rejecting.
 */
public record Truncate(int max) implements Validator {
    @Override
    public ValidationOutcome validate(String text) {
        int[] codePoints = text.codePoints().toArray();
        if (codePoints.length <= max) {
            return ValidationOutcome.pass();
        }
        String fixed = new String(codePoints, 0, max);
        return ValidationOutcome.failWithFix("text exceeds truncation length", fixed);
    }
}
