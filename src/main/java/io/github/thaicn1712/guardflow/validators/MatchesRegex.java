package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;
import java.util.regex.Pattern;

/** Fails on text that doesn't match the given pattern. */
public final class MatchesRegex implements Validator {
    private final Pattern pattern;

    public MatchesRegex(String pattern) {
        this.pattern = Pattern.compile(pattern);
    }

    @Override
    public ValidationOutcome validate(String text) {
        if (!pattern.matcher(text).find()) {
            return ValidationOutcome.fail("text does not match pattern \"" + pattern.pattern() + "\"");
        }
        return ValidationOutcome.pass();
    }
}
