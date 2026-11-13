package io.github.piotr_janczukowicz.gitlab.sdk.mirrors;

import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.fullPull;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.pull;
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
import io.github.piotr_janczukowicz.gitlab.api.pullmirroring.GitLabProjectPullMirroringUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.api.pullmirroring.GitLabPullMirror;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class PullMirrorUpdateTest {

    private static final String ID = "my-group/demo";
    private static final String PASSWORD = "not-a-real-password-for-the-mirror";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private PullMirror sut(final GitLabPullMirror response) {
        return new PullMirror(GitLabSdk.of(gitLab).project(ID), response);
    }

    private GitLabProjectPullMirroringUpdatePayload sentUpdate() throws IOException {
        final ArgumentCaptor<GitLabProjectPullMirroringUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectPullMirroringUpdatePayload.class);
        verify(gitLab.pullMirroring()).update(eq(ID), payload.capture());
        return payload.getValue();
    }

    private void stubUpdate() throws IOException {
        when(gitLab.pullMirroring().update(eq(ID), any(GitLabProjectPullMirroringUpdatePayload.class)))
                .thenReturn(fullPull(9L));
    }

    @Test
    void send_shouldSendOnlySetFields_whenEnabledIsSet() throws IOException {
        stubUpdate();

        final PullMirror result = sut(pull(9L)).update().enabled(true).send();

        final GitLabProjectPullMirroringUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.enabled()).isTrue();
            softly.assertThat(payload.url()).isNull();
            softly.assertThat(payload.authUser()).isNull();
            softly.assertThat(payload.authPassword()).isNull();
            softly.assertThat(payload.mirrorTriggerBuilds()).isNull();
            softly.assertThat(payload.onlyMirrorProtectedBranches()).isNull();
            softly.assertThat(payload.mirrorOverwritesDivergedBranches()).isNull();
            softly.assertThat(payload.mirrorBranchRegex()).isNull();
            softly.assertThat(result.id()).isEqualTo(9L);
        });
    }

    @Test
    void send_shouldSendEveryField_whenAllAreSet() throws IOException {
        stubUpdate();

        sut(pull(9L))
                .update()
                .enabled(false)
                .url("https://other.example.test/repo.git")
                .authUser("mirror-user")
                .authPassword(PASSWORD)
                .mirrorTriggerBuilds(true)
                .mirrorOverwritesDivergedBranches(true)
                .mirrorBranchRegex("^main$")
                .send();

        final GitLabProjectPullMirroringUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.enabled()).isFalse();
            softly.assertThat(payload.url()).isEqualTo("https://other.example.test/repo.git");
            softly.assertThat(payload.authUser()).isEqualTo("mirror-user");
            softly.assertThat(payload.authPassword()).isEqualTo(PASSWORD);
            softly.assertThat(payload.mirrorTriggerBuilds()).isTrue();
            softly.assertThat(payload.mirrorOverwritesDivergedBranches()).isTrue();
            softly.assertThat(payload.mirrorBranchRegex()).isEqualTo("^main$");
        });
    }

    @Test
    void update_shouldNotPrintThePassword_whenToStringIsCalled() {
        final PullMirrorUpdate update = sut(pull(9L)).update().authPassword(PASSWORD);

        assertThat(update.toString()).doesNotContain(PASSWORD);
    }

    @Test
    void send_shouldSendProtectedBranchesOnly_whenFlagSet() throws IOException {
        stubUpdate();

        sut(pull(9L)).update().onlyMirrorProtectedBranches(true).send();

        final GitLabProjectPullMirroringUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.onlyMirrorProtectedBranches()).isTrue();
            softly.assertThat(payload.mirrorBranchRegex()).isNull();
        });
    }

    @Test
    void send_shouldThrowIllegalArgumentException_whenFlagAndRegexSet() {
        final PullMirrorUpdate update =
                sut(pull(9L)).update().onlyMirrorProtectedBranches(true).mirrorBranchRegex("^main$");

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final PullMirrorUpdate update = sut(pull(9L)).update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void setters_shouldThrowOnBadArguments_whenNullOrBlank() {
        final PullMirrorUpdate update = sut(pull(9L)).update();

        final Throwable blankUrl = catchThrowable(() -> update.url(" "));
        final Throwable nullUser = catchThrowable(() -> update.authUser(null));
        final Throwable nullPassword = catchThrowable(() -> update.authPassword(null));
        final Throwable blankRegex = catchThrowable(() -> update.mirrorBranchRegex(" "));

        assertSoftly(softly -> {
            softly.assertThat(blankUrl).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(nullUser).isInstanceOf(NullPointerException.class);
            softly.assertThat(nullPassword).isInstanceOf(NullPointerException.class);
            softly.assertThat(blankRegex).isInstanceOf(IllegalArgumentException.class);
        });
    }
}
