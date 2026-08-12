package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;

/** Fails on text shorter than {@code min} code points. */
public record MinLength(int min) implements Validator {
    @Override
    public ValidationOutcome validate(String text) {
        int n = text.codePointCount(0, text.length());
        if (n < min) {
            return ValidationOutcome.fail("text is " + n + " code points, below min length " + min);
        }
        return ValidationOutcome.pass();
    }
}
