package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.sdk.tokens.AccessTokenScope;
import java.util.Collection;
import java.util.List;

/** Validates the arguments of the creation of a project or a group access token before any request is made. */
public final class TokenRequests {

    private TokenRequests() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Checks the scopes of a token and returns them as an immutable list.
     *
     * @param scopes the scopes
     * @return the scopes
     * @throws NullPointerException if the collection or a scope is {@code null}
     * @throws IllegalArgumentException if no scope is given
     */
    public static List<AccessTokenScope> requireScopes(final Collection<AccessTokenScope> scopes) {
        final List<AccessTokenScope> copy = List.copyOf(requireNonNull(scopes, "scopes"));
        if (copy.isEmpty()) {
            throw new IllegalArgumentException("At least one scope is required");
        }
        return copy;
    }
}
