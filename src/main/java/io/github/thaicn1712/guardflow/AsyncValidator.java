package io.github.thaicn1712.guardflow;

/**
 * Checks a piece of text against something that needs network access — a
 * moderation API, an LLM-as-judge call — anything a synchronous
 * {@link Validator} can't do. Modeled as a plain blocking call rather than
 * {@code CompletableFuture} chaining: on modern Java, run it on a virtual
 * thread and it costs nothing to block.
 */
@FunctionalInterface
public interface AsyncValidator {
    ValidationOutcome validate(String text) throws Exception;
}
