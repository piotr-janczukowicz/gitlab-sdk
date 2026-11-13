package io.github.piotr_janczukowicz.gitlab.sdk.deploy;

import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.key;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.deploykeys.GitLabDeployKeysProject;
import io.github.piotr_janczukowicz.gitlab.api.deploykeys.GitLabDeployKeysProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class DeployKeyTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private DeployKey sut(final GitLabDeployKeysProject response) {
        return new DeployKey(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenPushAndExpiryAreSet() {
        final Instant expires = Instant.parse("2027-01-01T00:00:00Z");
        final DeployKey sut = sut(GitLabDeployKeysProjectBuilder.builder()
                .id(5L)
                .title("ci")
                .canPush(true)
                .expiresAt(expires)
                .build());

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(5L);
            softly.assertThat(sut.title()).isEqualTo("ci");
            softly.assertThat(sut.canPush()).isTrue();
            softly.assertThat(sut.expiresAt()).contains(expires);
            softly.assertThat(sut.project().id()).isEqualTo(ID);
        });
    }

    @Test
    void accessors_shouldUseDefaults_whenOptionalFieldsAreMissing() {
        final DeployKey sut = sut(key(5L, "ci"));

        assertSoftly(softly -> {
            softly.assertThat(sut.canPush()).isFalse();
            softly.assertThat(sut.expiresAt()).isEmpty();
        });
    }

    @Test
    void delete_shouldCallCoreDelete_whenCalled() throws IOException {
        sut(key(5L, "ci")).delete();

        verify(gitLab.deployKeys().project()).delete(ID, 5L);
    }

    @Test
    void refresh_shouldReturnLoadedKey_whenPresent() throws IOException {
        when(gitLab.deployKeys().project().get(ID, 5L)).thenReturn(Optional.of(key(5L, "renamed")));

        final DeployKey refreshed = sut(key(5L, "ci")).refresh();

        assertThat(refreshed.title()).isEqualTo("renamed");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.deployKeys().project().get(ID, 5L)).thenReturn(Optional.empty());
        final DeployKey sut = sut(key(5L, "ci"));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("5");
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabDeployKeysProject record = key(5L, "ci");

        assertThat(sut(record).response()).isSameAs(record);
    }
}
