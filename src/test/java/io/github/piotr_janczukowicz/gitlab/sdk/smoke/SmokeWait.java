package io.github.piotr_janczukowicz.gitlab.sdk.smoke;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Predicate;

/** Polls a call until its result satisfies a condition, for state that GitLab settles asynchronously. */
final class SmokeWait {

    private SmokeWait() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** A call that is repeated while it is polled. */
    @FunctionalInterface
    interface Call<T> {
        T call() throws IOException;
    }

    /**
     * Calls {@code call} until the result satisfies {@code done} or the timeout has passed, sleeping {@code interval}
     * between calls. The call is made at least once.
     *
     * @param call the call to repeat
     * @param done the condition on a result
     * @param timeout how long to keep polling after the first call
     * @param interval the pause between calls
     * @param <T> the result type
     * @return the first result that satisfies {@code done}, else the last result; when the thread is interrupted the
     *     interrupt flag is set and the last result is returned
     * @throws IOException if a call fails
     */
    static <T> T until(final Call<T> call, final Predicate<T> done, final Duration timeout, final Duration interval)
            throws IOException {
        requireNonNull(call, "call");
        requireNonNull(done, "done");
        requireNonNull(timeout, "timeout");
        requireNonNull(interval, "interval");
        final Instant deadline = Instant.now().plus(timeout);
        T current = call.call();
        while (!done.test(current) && Instant.now().isBefore(deadline)) {
            try {
                Thread.sleep(interval);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                return current;
            }
            current = call.call();
        }
        return current;
    }
}
