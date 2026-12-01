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

    static List<DeployTokenScope> scopes(final GitLabDeployToken response) {
        return scopeNames(response).stream().map(DeployTokenScope::of).toList();
    }

    static List<String> scopeNames(final GitLabDeployToken response) {
        return ListUtils.copyNonNull(response.scopes());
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

    static String describe(final String type, final GitLabDeployTokenWithToken created) {
        return type + "[id=" + created.id() + ", name=" + created.name() + ", token=<redacted>]";
    }
}
