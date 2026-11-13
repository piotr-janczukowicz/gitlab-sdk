package io.github.piotr_janczukowicz.gitlab.sdk.tokens;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabResourceAccessTokenWithToken;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import java.time.Instant;
import java.util.Optional;

/**
 * An access token of a {@link Group} that was just created or rotated. GitLab returns the secret of a token only in
 * this answer, so {@link #token()} is the only place the SDK exposes it; keep it, because it cannot be loaded again.
 * The secret is never part of {@link #toString()}.
 */
public final class GroupCreatedAccessToken {

    private final GroupAccessToken accessToken;
    private final GitLabResourceAccessTokenWithToken response;

    /**
     * Wraps the answer of a creation or a rotation. Applications normally get this object from
     * {@link Group#createAccessToken} or {@link GroupAccessToken#rotate()}.
     *
     * @param group the group the token belongs to
     * @param response the answer of the creation
     * @throws NullPointerException if an argument is {@code null}
     */
    public GroupCreatedAccessToken(final Group group, final GitLabResourceAccessTokenWithToken response) {
        this.response = requireNonNull(response, "response");
        this.accessToken = new GroupAccessToken(requireNonNull(group, "group"), TokenValues.withoutSecret(response));
    }

    /**
     * Returns the group the token belongs to.
     *
     * @return the group
     */
    public Group group() {
        return accessToken.group();
    }

    /**
     * Returns the token without its secret.
     *
     * @return the access token
     */
    public GroupAccessToken accessToken() {
        return accessToken;
    }

    /**
     * Returns the secret of the token. This is the only time GitLab returns it.
     *
     * @return the secret
     */
    public String token() {
        return requireNonNull(response.token(), "token");
    }

    /**
     * Returns the time the group created access token was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the complete answer of the creation. The client redacts the secret in the record's {@code toString()} (a
     * unit test checks it), but the record's {@code token()} still holds it, as {@link #token()} does; keep the record
     * out of logs and serialized output.
     *
     * @return the response record
     */
    public GitLabResourceAccessTokenWithToken response() {
        return response;
    }
}
