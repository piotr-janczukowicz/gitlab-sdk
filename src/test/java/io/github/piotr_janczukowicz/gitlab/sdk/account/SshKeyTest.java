package io.github.piotr_janczukowicz.gitlab.sdk.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabSshKey;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabSshKeyBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class SshKeyTest {

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    @Test
    void delete_shouldCallDeleteWithTheKeyId_whenCalled() throws IOException {
        final SshKey sut = new SshKey(sdk, GitLabSshKeyBuilder.builder().id(3L).build());

        sut.delete();

        verify(gitLab.userSshAndGpgKeys()).delete(3L);
    }

    @Test
    void delete_shouldNotFail_whenKeyIsAlreadyGone() throws IOException {
        when(gitLab.userSshAndGpgKeys().delete(3L)).thenReturn(Optional.empty());
        final SshKey sut = new SshKey(sdk, GitLabSshKeyBuilder.builder().id(3L).build());

        final Throwable thrown = catchThrowable(sut::delete);

        assertThat(thrown).isNull();
    }

    @Test
    void accessors_shouldReadTheResponse_whenCalled() {
        final Instant expires = Instant.parse("2027-01-01T00:00:00Z");
        final GitLabSshKey response = GitLabSshKeyBuilder.builder()
                .id(3L)
                .title("laptop")
                .key("ssh-ed25519 AAAA")
                .expiresAt(expires)
                .build();

        final SshKey sut = new SshKey(sdk, response);

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(3L);
            softly.assertThat(sut.title()).isEqualTo("laptop");
            softly.assertThat(sut.key()).isEqualTo("ssh-ed25519 AAAA");
            softly.assertThat(sut.expiresAt()).contains(expires);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void expiresAt_shouldBeEmpty_whenKeyDoesNotExpire() {
        final SshKey sut = new SshKey(sdk, GitLabSshKeyBuilder.builder().id(3L).build());

        assertThat(sut.expiresAt()).isEmpty();
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenAnArgumentIsNull() {
        final GitLabSshKey response = GitLabSshKeyBuilder.builder().id(3L).build();

        assertSoftly(softly -> {
            softly.assertThat(catchThrowable(() -> new SshKey(null, response)))
                    .isInstanceOf(NullPointerException.class);
            softly.assertThat(catchThrowable(() -> new SshKey(sdk, null))).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void refresh_shouldReturnNewObject_whenKeyStillExists() throws IOException {
        final GitLabSshKey reloaded = GitLabSshKeyBuilder.builder().id(3L).build();
        when(gitLab.userSshAndGpgKeys().get(3L)).thenReturn(Optional.of(reloaded));
        final SshKey sut = new SshKey(sdk, GitLabSshKeyBuilder.builder().id(3L).build());

        final SshKey result = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(result).isNotSameAs(sut);
            softly.assertThat(result.response()).isSameAs(reloaded);
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.userSshAndGpgKeys().get(3L)).thenReturn(Optional.empty());
        final SshKey sut = new SshKey(sdk, GitLabSshKeyBuilder.builder().id(3L).build());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("SSH key 3 is gone");
    }
}
