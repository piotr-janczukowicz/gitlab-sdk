package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class GoneTest {

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<Gone> constructor = Gone.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void requirePresent_shouldReturnTheValue_whenPresent() {
        final String value = Gone.requirePresent(Optional.of("found"), "Thing 1");

        assertThat(value).isEqualTo("found");
    }

    @Test
    void requirePresent_shouldThrowIllegalStateException_whenEmpty() {
        final Throwable thrown = catchThrowable(() -> Gone.requirePresent(Optional.empty(), "Thing 1"));

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessage("Thing 1 is gone");
    }

    @Test
    void requirePresent_shouldThrowNullPointerException_whenFoundIsNull() {
        final Throwable thrown = catchThrowable(() -> Gone.requirePresent(null, "Thing 1"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessage("found must not be null");
    }
}
