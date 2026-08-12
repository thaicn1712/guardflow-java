package io.github.thaicn1712.guardflow;

/** Checks a piece of text synchronously. */
@FunctionalInterface
public interface Validator {
    ValidationOutcome validate(String text);
}
