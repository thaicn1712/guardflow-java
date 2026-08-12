package io.github.thaicn1712.guardflow.examples;

import io.github.thaicn1712.guardflow.Guard;
import io.github.thaicn1712.guardflow.GuardFlow;
import io.github.thaicn1712.guardflow.Handler;
import io.github.thaicn1712.guardflow.validators.MinLength;
import io.github.thaicn1712.guardflow.validators.NotEmpty;
import java.util.concurrent.atomic.AtomicInteger;

/** A flaky "LLM" that sometimes answers too short to be useful, guarded (retried until long enough). */
public final class RetryUntilValidExample {
    public static void main(String[] args) throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        Handler flakyLlm = input -> {
            int attempt = attempts.incrementAndGet();
            return attempt < 2 ? "not sure" : "the quick brown fox jumps over the lazy dog";
        };

        Guard guard = Guard.create().with(new NotEmpty()).with(new MinLength(15));
        Handler guarded = GuardFlow.withGuard(flakyLlm, guard, 3);

        String output = guarded.run("what does the fox say?");
        System.out.println("accepted response: " + output);
        System.out.println("attempts taken: " + attempts.get());
    }
}
