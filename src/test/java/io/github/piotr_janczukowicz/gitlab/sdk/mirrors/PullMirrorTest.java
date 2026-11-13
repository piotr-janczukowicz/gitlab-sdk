package io.github.piotr_janczukowicz.gitlab.sdk.mirrors;

import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.UPDATED;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.URL_WITH_CREDENTIALS;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.barePull;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.fullPull;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.pull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.pullmirroring.GitLabPullMirror;
import io.github.piotr_janczukowicz.gitlab.client.exception.GitLabNotFoundException;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@UnitTest
class PullMirrorTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private PullMirror sut(final GitLabPullMirror response) {
        return new PullMirror(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsPresent() {
        final PullMirror sut = sut(fullPull(9L));

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(9L);
            softly.assertThat(sut.project().id()).isEqualTo(ID);
            softly.assertThat(sut.url()).contains(URL_WITH_CREDENTIALS);
            softly.assertThat(sut.isEnabled()).isTrue();
            softly.assertThat(sut.updateStatus()).contains("finished");
            softly.assertThat(sut.lastError()).contains("none yet");
            softly.assertThat(sut.lastUpdateAt()).contains(UPDATED);
            softly.assertThat(sut.lastUpdateStartedAt()).contains(UPDATED.minusSeconds(5));
            softly.assertThat(sut.lastSuccessfulUpdateAt()).contains(UPDATED);
            softly.assertThat(sut.triggersBuilds()).isTrue();
            softly.assertThat(sut.mirrorsOnlyProtectedBranches()).isTrue();
            softly.assertThat(sut.mirrorOverwritesDivergedBranches()).isTrue();
            softly.assertThat(sut.mirrorBranchRegex()).contains("^release/");
        });
    }

    @Test
    void accessors_shouldBeEmptyOrFalse_whenResponseLeavesFieldsOut() {
        final PullMirror sut = sut(barePull(9L));

        assertSoftly(softly -> {
            softly.assertThat(sut.url()).isEmpty();
            softly.assertThat(sut.isEnabled()).isFalse();
            softly.assertThat(sut.updateStatus()).isEmpty();
            softly.assertThat(sut.lastError()).isEmpty();
            softly.assertThat(sut.lastUpdateAt()).isEmpty();
            softly.assertThat(sut.triggersBuilds()).isFalse();
            softly.assertThat(sut.mirrorsOnlyProtectedBranches()).isFalse();
            softly.assertThat(sut.mirrorOverwritesDivergedBranches()).isFalse();
            softly.assertThat(sut.mirrorBranchRegex()).isEmpty();
        });
    }

    @Test
    void toString_shouldNotContainTheAddress_whenPrinted() {
        assertThat(sut(pull(9L)).toString())
                .doesNotContain("not-a-real-password")
                .doesNotContain("mirror-user");
    }

    @Test
    void refresh_shouldReturnLoadedMirror_whenPresent() throws IOException {
        when(gitLab.pullMirroring().get(ID)).thenReturn(fullPull(9L));

        final PullMirror refreshed = sut(pull(9L)).refresh();

        assertThat(refreshed.isEnabled()).isTrue();
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.pullMirroring().get(ID)).thenThrow(mock(GitLabNotFoundException.class));
        final PullMirror sut = sut(pull(9L));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabPullMirror record = pull(9L);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
