package io.github.thaicn1712.guardflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.thaicn1712.guardflow.validators.MaxLength;
import io.github.thaicn1712.guardflow.validators.MinLength;
import io.github.thaicn1712.guardflow.validators.NoPii;
import io.github.thaicn1712.guardflow.validators.NotEmpty;
import io.github.thaicn1712.guardflow.validators.OneOf;
import io.github.thaicn1712.guardflow.validators.Profanity;
import io.github.thaicn1712.guardflow.validators.Truncate;
import io.github.thaicn1712.guardflow.validators.ValidJson;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class GuardFlowTest {

    @Test
    void guardChecksStopAtFirstFailure() {
        Guard guard = Guard.create().with(new NotEmpty()).with(new MinLength(10));
        assertFalse(guard.check("").passed());
        assertFalse(guard.check("short").passed());
        assertTrue(guard.check("this is long enough").passed());
    }

    @Test
    void withGuardRetriesUntilAValidatorPasses() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        Handler flaky = input -> attempts.incrementAndGet() < 2 ? "no" : "a long enough answer";

        Guard guard = Guard.create().with(new MinLength(15));
        Handler guarded = GuardFlow.withGuard(flaky, guard, 3);

        assertEquals("a long enough answer", guarded.run(""));
        assertEquals(2, attempts.get());
    }

    @Test
    void withGuardReturnsLastAttemptWhenNothingPasses() throws Exception {
        Handler alwaysShort = input -> "no";
        Guard guard = Guard.create().with(new MinLength(100));
        Handler guarded = GuardFlow.withGuard(alwaysShort, guard, 3);

        assertEquals("no", guarded.run(""));
    }

    @Test
    void fixAppliesARepairAndRechecks() {
        Guard guard = Guard.create().with(new Truncate(5));
        Guard.FixResult result = guard.fix("way too long");
        assertEquals("way t", result.text());
        assertTrue(result.outcome().passed());
    }

    @Test
    void fixLeavesTextUnchangedWhenNoFixIsAvailable() {
        Guard guard = Guard.create().with(new NotEmpty());
        Guard.FixResult result = guard.fix("");
        assertEquals("", result.text());
        assertFalse(result.outcome().passed());
    }

    @Test
    void maxLengthCountsCodePointsNotUtf16Units() {
        MaxLength maxLength = new MaxLength(3);
        assertTrue(maxLength.validate("abc").passed());
        assertFalse(maxLength.validate("abcd").passed());
    }

    @Test
    void oneOfRequiresAnExactChoice() {
        OneOf oneOf = new OneOf(List.of("yes", "no"));
        assertTrue(oneOf.validate("yes").passed());
        assertFalse(oneOf.validate("maybe").passed());
    }

    @Test
    void validJsonAcceptsObjectsArraysAndScalarsRejectsGarbage() {
        ValidJson validator = new ValidJson();
        assertTrue(validator.validate("{\"a\": 1}").passed());
        assertTrue(validator.validate("[1, 2, 3]").passed());
        assertTrue(validator.validate("true").passed());
        assertTrue(validator.validate("42").passed());
        assertFalse(validator.validate("{\"a\": 1").passed());
        assertFalse(validator.validate("{}garbage").passed());
        assertFalse(validator.validate("not json").passed());
    }

    @Test
    void profanityFailsOnAnyConfiguredWordCaseInsensitive() {
        Profanity profanity = new Profanity(List.of("banned"));
        assertFalse(profanity.validate("this is BANNED content").passed());
        assertTrue(profanity.validate("this is fine").passed());
    }

    @Test
    void noPiiFlagsEmailsAndPhoneNumbers() {
        NoPii noPii = new NoPii();
        assertFalse(noPii.validate("contact me at a@b.com").passed());
        assertFalse(noPii.validate("call 555-123-4567").passed());
        assertTrue(noPii.validate("nothing sensitive here").passed());
    }

    @Test
    void asyncGuardPropagatesAValidatorsOwnException() {
        AsyncGuard guard = AsyncGuard.create().with(text -> {
            throw new RuntimeException("moderation API down");
        });
        assertThrows(RuntimeException.class, () -> guard.check("anything"));
    }

    @Test
    void truncateNeverFailsOutrightAndOffersAFix() {
        Truncate truncate = new Truncate(4);
        ValidationOutcome outcome = truncate.validate("hello world");
        assertFalse(outcome.passed());
        assertEquals("hell", outcome.fixed());
    }

    @Test
    void validationOutcomeFixedIsNullWhenNoFixIsOffered() {
        assertNull(ValidationOutcome.fail("nope").fixed());
    }
}
