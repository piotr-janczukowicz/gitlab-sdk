package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import java.util.Optional;

/** Refuses a reload of an object that GitLab no longer has. */
public final class Resources {

    private Resources() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Returns the object a reload found, or refuses a reload of an object that GitLab no longer has.
     *
     * @param found the result of the lookup
     * @param description what was looked up, such as {@code "Access token 12"}; the message is this text followed by
     *     {@code " is gone"}
     * @param <T> the type of the object
     * @return the found object
     * @throws NullPointerException if {@code found} is {@code null}
     * @throws IllegalStateException if {@code found} is empty
     */
    public static <T> T requirePresent(final Optional<T> found, final String description) {
        return requireNonNull(found, "found").orElseThrow(() -> new IllegalStateException(description + " is gone"));
    }
}
