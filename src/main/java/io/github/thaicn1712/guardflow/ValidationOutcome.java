package io.github.thaicn1712.guardflow;

/**
 * The result of running one {@link Validator} against a piece of text.
 *
 * @param fixed a corrected version of the text, if the validator that
 *              produced this outcome can repair what it rejects (e.g.
 *              {@link io.github.thaicn1712.guardflow.validators.Truncate});
 *              {@code null} means no fix is available.
 */
public record ValidationOutcome(boolean passed, String reason, String fixed) {
    public static ValidationOutcome pass() {
        return new ValidationOutcome(true, null, null);
    }

    public static ValidationOutcome fail(String reason) {
        return new ValidationOutcome(false, reason, null);
    }

    public static ValidationOutcome failWithFix(String reason, String fixed) {
        return new ValidationOutcome(false, reason, fixed);
    }
}
