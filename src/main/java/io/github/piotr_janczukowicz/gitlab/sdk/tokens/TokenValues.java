package io.github.piotr_janczukowicz.gitlab.sdk.tokens;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabResourceAccessTokenWithToken;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabResourceAccessToken;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabResourceAccessTokenResourceType;
import io.github.piotr_janczukowicz.util.ListUtils;
import java.util.List;

/** Values and conversions shared by the classes of the tokens package. */
final class TokenValues {

    private TokenValues() {
        throw new UnsupportedOperationException("Utility class");
    }

    static List<String> scopeNames(final GitLabResourceAccessToken response) {
        return ListUtils.copyOrEmpty(response.scopes());
    }

    static GitLabResourceAccessToken withoutSecret(final GitLabResourceAccessTokenWithToken created) {
        return new GitLabResourceAccessToken(
                created.id(),
                created.name(),
                created.revoked(),
                created.createdAt(),
                created.description(),
                created.scopes(),
                created.userId(),
                created.lastUsedAt(),
                created.lastUsedIps(),
                created.granularScopes(),
                created.active(),
                created.granular(),
                created.expiresAt(),
                created.accessLevel(),
                created.role(),
                created.resourceType() == null
                        ? null
                        : GitLabResourceAccessTokenResourceType.valueOf(
                                created.resourceType().name()),
                created.resourceId());
    }
}
