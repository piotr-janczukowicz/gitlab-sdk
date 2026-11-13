package io.github.piotr_janczukowicz.gitlab.sdk.mirrors;

import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.fullRemote;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.remote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.remotemirrors.GitLabProjectRemoteMirrorsUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.api.remotemirrors.GitLabRemoteMirror;
import io.github.piotr_janczukowicz.gitlab.api.remotemirrors.GitLabRemoteMirrorAuthMethod;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class RemoteMirrorUpdateTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private RemoteMirror sut(final GitLabRemoteMirror response) {
        return new RemoteMirror(GitLabSdk.of(gitLab).project(ID), response);
    }

    private GitLabProjectRemoteMirrorsUpdatePayload sentUpdate() throws IOException {
        final ArgumentCaptor<GitLabProjectRemoteMirrorsUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectRemoteMirrorsUpdatePayload.class);
        verify(gitLab.remoteMirrors()).update(eq(ID), eq("5"), payload.capture());
        return payload.getValue();
    }

    private void stubUpdate() throws IOException {
        when(gitLab.remoteMirrors().update(eq(ID), eq("5"), any(GitLabProjectRemoteMirrorsUpdatePayload.class)))
                .thenReturn(fullRemote(5L));
    }

    @Test
    void send_shouldSendOnlySetFields_whenEnabledIsSet() throws IOException {
        stubUpdate();

        final RemoteMirror result = sut(remote(5L)).update().enabled(true).send();

        final GitLabProjectRemoteMirrorsUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.enabled()).isTrue();
            softly.assertThat(payload.authMethod()).isNull();
            softly.assertThat(payload.keepDivergentRefs()).isNull();
            softly.assertThat(payload.onlyProtectedBranches()).isNull();
            softly.assertThat(payload.mirrorBranchRegex()).isNull();
            softly.assertThat(payload.hostKeys()).isNull();
            softly.assertThat(result.id()).isEqualTo(5L);
        });
    }

    @Test
    void mirrorBranchRegex_shouldSendTheRegex_whenGiven() throws IOException {
        stubUpdate();

        sut(remote(5L)).update().mirrorBranchRegex("^release/").send();

        assertThat(sentUpdate().mirrorBranchRegex()).isEqualTo("^release/");
    }

    @Test
    void send_shouldSendEveryField_whenAllAreSet() throws IOException {
        stubUpdate();

        sut(remote(5L))
                .update()
                .enabled(false)
                .authMethod(GitLabRemoteMirrorAuthMethod.SSH_PUBLIC_KEY)
                .keepDivergentRefs(true)
                .onlyProtectedBranches(true)
                .hostKeys(List.of("host-key-one", "host-key-two"))
                .send();

        final GitLabProjectRemoteMirrorsUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.enabled()).isFalse();
            softly.assertThat(payload.authMethod()).isEqualTo(GitLabRemoteMirrorAuthMethod.SSH_PUBLIC_KEY);
            softly.assertThat(payload.keepDivergentRefs()).isTrue();
            softly.assertThat(payload.onlyProtectedBranches()).isTrue();
            softly.assertThat(payload.hostKeys()).containsExactly("host-key-one", "host-key-two");
        });
    }

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final RemoteMirrorUpdate update = sut(remote(5L)).update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void setters_shouldThrowOnBadArguments_whenNullOrBlank() {
        final RemoteMirrorUpdate update = sut(remote(5L)).update();

        final Throwable nullMethod = catchThrowable(() -> update.authMethod(null));
        final Throwable blankRegex = catchThrowable(() -> update.mirrorBranchRegex(" "));
        final Throwable blankKey = catchThrowable(() -> update.hostKeys(List.of(" ")));
        final Throwable nullKeys = catchThrowable(() -> update.hostKeys(null));

        assertSoftly(softly -> {
            softly.assertThat(nullMethod).isInstanceOf(NullPointerException.class);
            softly.assertThat(blankRegex).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(blankKey).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(nullKeys).isInstanceOf(NullPointerException.class);
        });
    }
}
