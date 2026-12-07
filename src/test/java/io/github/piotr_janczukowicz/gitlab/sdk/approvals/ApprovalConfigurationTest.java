package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.fullSettings;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.settings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.mergerequestapprovals.GitLabApprovalSettings;
import io.github.piotr_janczukowicz.gitlab.client.exception.GitLabNotFoundException;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@UnitTest
class ApprovalConfigurationTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private ApprovalConfiguration sut(final GitLabApprovalSettings response) {
        return new ApprovalConfiguration(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFlagsAreSet() {
        final ApprovalConfiguration sut = sut(fullSettings());

        assertSoftly(softly -> {
            softly.assertThat(sut.project().id()).isEqualTo(ID);
            softly.assertThat(sut.resetsApprovalsOnPush()).isTrue();
            softly.assertThat(sut.usesSelectiveCodeOwnerRemovals()).isTrue();
            softly.assertThat(sut.disablesOverridingApproversPerMergeRequest()).isTrue();
            softly.assertThat(sut.allowsAuthorApproval()).isTrue();
            softly.assertThat(sut.disablesCommittersApproval()).isTrue();
            softly.assertThat(sut.requiresReauthenticationToApprove()).isTrue();
        });
    }

    @Test
    void refresh_shouldReturnLoadedConfiguration_whenPresent() throws IOException {
        when(gitLab.mergeRequestApprovals().getApprovals(ID)).thenReturn(fullSettings());

        final ApprovalConfiguration refreshed = sut(settings()).refresh();

        assertThat(refreshed.usesSelectiveCodeOwnerRemovals()).isTrue();
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.mergeRequestApprovals().getApprovals(ID)).thenThrow(mock(GitLabNotFoundException.class));
        final ApprovalConfiguration sut = sut(settings());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void response_shouldReturnRecordWithTheDeprecatedFields_whenCalled() {
        final GitLabApprovalSettings record = fullSettings();

        assertThat(sut(record).response()).isSameAs(record);
    }
}
