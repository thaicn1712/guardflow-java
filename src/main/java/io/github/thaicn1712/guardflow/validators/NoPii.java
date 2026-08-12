package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;
import java.util.regex.Pattern;

/**
 * Fails if text contains what looks like an email address or a US-style
 * phone number. Pattern-based, not exhaustive — pair with an
 * {@link io.github.thaicn1712.guardflow.AsyncValidator} backed by a real
 * PII-detection service for anything that needs to be airtight.
 */
public final class NoPii implements Validator {
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE = Pattern.compile("\\b\\d{3}[-.\\s]?\\d{3}[-.\\s]?\\d{4}\\b");

    @Override
    public ValidationOutcome validate(String text) {
        if (EMAIL.matcher(text).find()) {
            return ValidationOutcome.fail("text appears to contain an email address");
        }
        if (PHONE.matcher(text).find()) {
            return ValidationOutcome.fail("text appears to contain a phone number");
        }
        return ValidationOutcome.pass();
    }
}
