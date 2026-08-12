package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;
import java.util.List;

/** Fails if text contains any of {@code words} (case-insensitive). Uses a small built-in list by default — pass your own for a real deny list. */
public record Profanity(List<String> words) implements Validator {
    private static final List<String> DEFAULT_WORDS = List.of("damn", "hell", "crap");

    /** A Profanity validator using a small built-in word list. */
    public static Profanity withDefaultWords() {
        return new Profanity(DEFAULT_WORDS);
    }

    @Override
    public ValidationOutcome validate(String text) {
        String lower = text.toLowerCase();
        for (String word : words) {
            if (lower.contains(word.toLowerCase())) {
                return ValidationOutcome.fail("text contains disallowed word \"" + word + "\"");
            }
        }
        return ValidationOutcome.pass();
    }
}
