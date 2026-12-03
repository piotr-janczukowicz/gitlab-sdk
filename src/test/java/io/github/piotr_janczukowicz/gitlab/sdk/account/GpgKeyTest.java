package io.github.piotr_janczukowicz.gitlab.sdk.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.keys.GitLabGpgKey;
import io.github.piotr_janczukowicz.gitlab.api.keys.GitLabGpgKeyBuilder;
import io.github.piotr_janczukowicz.gitlab.api.keys.GitLabKeysApi;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class GpgKeyTest {

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    @Test
    void delete_shouldPropagateTheCoreException_whenTheCoreFails() throws IOException {
        final GitLabKeysApi api = gitLab.keys();
        doThrow(new IOException("gone")).when(api).deleteUserGpgKey(6L);
        final GpgKey sut = new GpgKey(sdk, GitLabGpgKeyBuilder.builder().id(6L).build());

        final Throwable thrown = catchThrowable(sut::delete);

        assertThat(thrown).isInstanceOf(IOException.class).hasMessage("gone");
    }

    @Test
    void delete_shouldCallDeleteWithTheKeyId_whenCalled() throws IOException {
        final GpgKey sut = new GpgKey(sdk, GitLabGpgKeyBuilder.builder().id(6L).build());

        sut.delete();

        verify(gitLab.keys()).deleteUserGpgKey(6L);
    }

    @Test
    void accessors_shouldReadTheResponse_whenCalled() {
        final Instant created = Instant.parse("2026-01-01T00:00:00Z");
        final GitLabGpgKey response = GitLabGpgKeyBuilder.builder()
                .id(6L)
                .key("armored")
                .createdAt(created)
                .build();

        final GpgKey sut = new GpgKey(sdk, response);

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(6L);
            softly.assertThat(sut.key()).isEqualTo("armored");
            softly.assertThat(sut.createdAt()).contains(created);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void createdAt_shouldBeEmpty_whenGitLabLeavesItOut() {
        final GpgKey sut = new GpgKey(sdk, GitLabGpgKeyBuilder.builder().id(6L).build());

        assertThat(sut.createdAt()).isEmpty();
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenAnArgumentIsNull() {
        final GitLabGpgKey response = GitLabGpgKeyBuilder.builder().id(6L).build();

        assertSoftly(softly -> {
            softly.assertThat(catchThrowable(() -> new GpgKey(null, response)))
                    .isInstanceOf(NullPointerException.class);
            softly.assertThat(catchThrowable(() -> new GpgKey(sdk, null))).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void refresh_shouldReturnNewObject_whenKeyStillExists() throws IOException {
        final GitLabGpgKey reloaded = GitLabGpgKeyBuilder.builder().id(6L).build();
        when(gitLab.keys().getUserGpgKey(6L)).thenReturn(Optional.of(reloaded));
        final GpgKey sut = new GpgKey(sdk, GitLabGpgKeyBuilder.builder().id(6L).build());

        final GpgKey result = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(result).isNotSameAs(sut);
            softly.assertThat(result.response()).isSameAs(reloaded);
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.keys().getUserGpgKey(6L)).thenReturn(Optional.empty());
        final GpgKey sut = new GpgKey(sdk, GitLabGpgKeyBuilder.builder().id(6L).build());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("GPG key 6 is gone");
    }
}
