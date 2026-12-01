package io.github.piotr_janczukowicz.gitlab.sdk.members;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.jspecify.annotations.Nullable;

/** Conversions shared by the project and group member classes. */
final class MemberValues {

    private MemberValues() {
        throw new UnsupportedOperationException("Utility class");
    }

    static int accessLevelValue(final @Nullable Integer accessLevel) {
        return requireNonNull(accessLevel, "accessLevel");
    }

    static Instant startOfDayUtc(final LocalDate date) {
        return requireNonNull(date, "date").atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
