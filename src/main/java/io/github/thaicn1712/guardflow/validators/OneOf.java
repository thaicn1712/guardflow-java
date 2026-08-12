package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;
import java.util.List;

/** Fails unless text exactly matches one of {@code choices}. */
public record OneOf(List<String> choices) implements Validator {
    @Override
    public ValidationOutcome validate(String text) {
        if (choices.contains(text)) {
            return ValidationOutcome.pass();
        }
        return ValidationOutcome.fail("text \"" + text + "\" is not one of " + choices);
    }
}
