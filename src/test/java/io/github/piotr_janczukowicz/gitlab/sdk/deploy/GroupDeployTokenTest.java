package io.github.piotr_janczukowicz.gitlab.sdk.deploy;

import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.token;
import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.tokenWithScopes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployToken;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployTokenBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupDeployTokenTest {

    private static final String PROJECT_ID = "my-group/demo";
    private static final String GROUP_ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    private GroupDeployToken sut(final GitLabDeployToken response) {
        return new GroupDeployToken(sdk.group(GROUP_ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsAreSet() {
        final GroupDeployToken sut = sut(GitLabDeployTokenBuilder.builder()
                .id(9L)
                .name("ci")
                .username("deployer")
                .scopes(List.of("read_package_registry"))
                .revoked(false)
                .expired(false)
                .build());

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(9L);
            softly.assertThat(sut.name()).isEqualTo("ci");
            softly.assertThat(sut.username()).contains("deployer");
            softly.assertThat(sut.expiresAt()).isEmpty();
            softly.assertThat(sut.scopes()).containsExactly(DeployTokenScope.READ_PACKAGE_REGISTRY);
            softly.assertThat(sut.scopeNames()).containsExactly("read_package_registry");
            softly.assertThat(sut.isRevoked()).isFalse();
            softly.assertThat(sut.isExpired()).isFalse();
            softly.assertThat(sut.group().id()).isEqualTo(GROUP_ID);
        });
    }

    @Test
    void scopes_shouldThrowIllegalArgumentException_whenUnknownScope() {
        final GroupDeployToken sut = sut(tokenWithScopes(9L, "ci", List.of("launch_rockets")));

        final Throwable thrown = catchThrowable(sut::scopes);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        assertThat(sut.scopeNames()).containsExactly("launch_rockets");
    }

    @Test
    void delete_shouldCallCoreDelete_whenCalled() throws IOException {
        sut(token(9L, "ci")).delete();

        verify(gitLab.deployTokens().group()).delete(GROUP_ID, 9L);
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabDeployToken record = token(9L, "ci");

        assertThat(sut(record).response()).isSameAs(record);
    }

    @Test
    void refresh_shouldReturnLoadedToken_whenPresent() throws IOException {
        when(gitLab.deployTokens().group().get(GROUP_ID, 9L)).thenReturn(Optional.of(token(9L, "renamed")));

        final GroupDeployToken refreshed = sut(token(9L, "ci")).refresh();

        assertThat(refreshed.name()).isEqualTo("renamed");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.deployTokens().group().get(GROUP_ID, 9L)).thenReturn(Optional.empty());
        final GroupDeployToken sut = sut(token(9L, "ci"));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("9");
    }
}
