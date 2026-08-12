package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;

/** Fails on text longer than {@code max} code points. */
public record MaxLength(int max) implements Validator {
    @Override
    public ValidationOutcome validate(String text) {
        int n = text.codePointCount(0, text.length());
        if (n > max) {
            return ValidationOutcome.fail("text is " + n + " code points, exceeds max length " + max);
        }
        return ValidationOutcome.pass();
    }
}
