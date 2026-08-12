package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;

/** Fails on text that is empty or all whitespace. */
public final class NotEmpty implements Validator {
    @Override
    public ValidationOutcome validate(String text) {
        if (text.strip().isEmpty()) {
            return ValidationOutcome.fail("text is empty");
        }
        return ValidationOutcome.pass();
    }
}
