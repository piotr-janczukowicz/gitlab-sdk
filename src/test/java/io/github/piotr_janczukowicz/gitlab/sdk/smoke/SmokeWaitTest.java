package io.github.piotr_janczukowicz.gitlab.sdk.smoke;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

@UnitTest
class SmokeWaitTest {

    private static final Duration SHORT = Duration.ofMillis(1);

    @Test
    void until_shouldCallOnce_whenFirstResultIsDone() throws IOException {
        final AtomicInteger calls = new AtomicInteger();

        final int result = SmokeWait.until(calls::incrementAndGet, value -> true, Duration.ofSeconds(5), SHORT);

        assertThat(result).isEqualTo(1);
        assertThat(calls).hasValue(1);
    }

    @Test
    void until_shouldPollAgain_whenResultIsNotDone() throws IOException {
        final AtomicInteger calls = new AtomicInteger();

        final int result = SmokeWait.until(calls::incrementAndGet, value -> value >= 3, Duration.ofSeconds(5), SHORT);

        assertThat(result).isEqualTo(3);
    }

    @Test
    void until_shouldReturnLastResult_whenTimeoutPasses() throws IOException {
        final AtomicInteger calls = new AtomicInteger();

        final int result = SmokeWait.until(calls::incrementAndGet, value -> false, Duration.ZERO, SHORT);

        assertThat(result).isEqualTo(1);
    }

    @Test
    void until_shouldSetInterruptFlag_whenThreadIsInterrupted() throws IOException {
        Thread.currentThread().interrupt();

        final int result = SmokeWait.until(() -> 7, value -> false, Duration.ofSeconds(5), SHORT);

        assertThat(result).isEqualTo(7);
        assertThat(Thread.interrupted()).isTrue();
    }
}
