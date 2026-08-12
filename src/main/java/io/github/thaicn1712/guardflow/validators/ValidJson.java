package io.github.thaicn1712.guardflow.validators;

import io.github.thaicn1712.guardflow.ValidationOutcome;
import io.github.thaicn1712.guardflow.Validator;
import java.util.regex.Pattern;

/**
 * Fails on text that doesn't parse as JSON. A minimal, dependency-free
 * structural check — not a full RFC 8259 parser — good enough to catch a
 * truncated or malformed LLM response (unbalanced brackets, an unterminated
 * string, trailing garbage after the value) without pulling in a JSON
 * library just for this one check.
 */
public final class ValidJson implements Validator {
    private static final Pattern BARE_SCALAR =
            Pattern.compile("^(true|false|null|-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?)$");

    @Override
    public ValidationOutcome validate(String text) {
        String trimmed = text.strip();
        if (trimmed.isEmpty()) {
            return ValidationOutcome.fail("invalid JSON: empty text");
        }

        char first = trimmed.charAt(0);
        if (first != '{' && first != '[' && first != '"') {
            if (BARE_SCALAR.matcher(trimmed).matches()) {
                return ValidationOutcome.pass();
            }
            return ValidationOutcome.fail("invalid JSON: does not start with a JSON value");
        }

        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        int endOfValue = -1;

        for (int i = 0; i < trimmed.length(); i++) {
            if (endOfValue != -1 && !Character.isWhitespace(trimmed.charAt(i))) {
                return ValidationOutcome.fail("invalid JSON: trailing content after the value");
            }
            char c = trimmed.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                    if (depth == 0) {
                        endOfValue = i + 1;
                    }
                }
                continue;
            }
            switch (c) {
                case '"' -> inString = true;
                case '{', '[' -> depth++;
                case '}', ']' -> {
                    depth--;
                    if (depth < 0) {
                        return ValidationOutcome.fail("invalid JSON: unbalanced closing bracket");
                    }
                    if (depth == 0) {
                        endOfValue = i + 1;
                    }
                }
                default -> {
                }
            }
        }

        if (inString) {
            return ValidationOutcome.fail("invalid JSON: unterminated string");
        }
        if (depth != 0) {
            return ValidationOutcome.fail("invalid JSON: unbalanced brackets");
        }
        return ValidationOutcome.pass();
    }
}
