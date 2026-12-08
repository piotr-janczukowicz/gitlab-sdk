package io.github.piotr_janczukowicz.gitlab.sdk.deploy;

import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployToken;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployTokenWithToken;
import io.github.piotr_janczukowicz.util.ListUtils;
import java.util.List;

/** Values and conversions shared by the classes of the deploy package. */
final class DeployValues {

    private DeployValues() {
        throw new UnsupportedOperationException("Utility class");
    }

    static List<String> scopeNames(final GitLabDeployToken response) {
        return ListUtils.copyOrEmpty(response.scopes());
    }

    static GitLabDeployToken withoutSecret(final GitLabDeployTokenWithToken created) {
        return new GitLabDeployToken(
                created.id(),
                created.name(),
                created.username(),
                created.expiresAt(),
                created.scopes(),
                created.revoked(),
                created.expired());
    }
}
