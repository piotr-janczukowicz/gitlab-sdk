package io.github.piotr_janczukowicz.gitlab.sdk.pushrules;

import static io.github.piotr_janczukowicz.gitlab.sdk.pushrules.PushRulesFixtures.CREATED;
import static io.github.piotr_janczukowicz.gitlab.sdk.pushrules.PushRulesFixtures.fullRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.pushrules.PushRulesFixtures.rule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.projectpushrules.GitLabProjectPushRule;
import io.github.piotr_janczukowicz.gitlab.client.exception.GitLabNotFoundException;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@UnitTest
class PushRulesTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private PushRules sut(final GitLabProjectPushRule response) {
        return new PushRules(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsPresent() {
        final PushRules sut = sut(fullRule(3L));

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(3L);
            softly.assertThat(sut.project().id()).isEqualTo(ID);
            softly.assertThat(sut.createdAt()).contains(CREATED);
            softly.assertThat(sut.commitMessageRegex()).contains("^JIRA-\\d+");
            softly.assertThat(sut.commitMessageNegativeRegex()).contains("WIP");
            softly.assertThat(sut.branchNameRegex()).contains("^feature/");
            softly.assertThat(sut.authorEmailRegex()).contains("@example\\.test$");
            softly.assertThat(sut.fileNameRegex()).contains("\\.exe$");
            softly.assertThat(sut.maxFileSize()).hasValue(5L);
            softly.assertThat(sut.deniesTagDeletion()).isTrue();
            softly.assertThat(sut.checksMembers()).isTrue();
            softly.assertThat(sut.preventsSecrets()).isTrue();
            softly.assertThat(sut.checksCommitter()).isTrue();
            softly.assertThat(sut.checksCommitterName()).isTrue();
            softly.assertThat(sut.rejectsUnsignedCommits()).isTrue();
            softly.assertThat(sut.rejectsNonDcoCommits()).isTrue();
        });
    }

    @Test
    void accessors_shouldBeEmptyOrFalse_whenResponseLeavesFieldsOut() {
        final PushRules sut = sut(rule(3L));

        assertSoftly(softly -> {
            softly.assertThat(sut.createdAt()).isEmpty();
            softly.assertThat(sut.commitMessageRegex()).isEmpty();
            softly.assertThat(sut.commitMessageNegativeRegex()).isEmpty();
            softly.assertThat(sut.branchNameRegex()).isEmpty();
            softly.assertThat(sut.authorEmailRegex()).isEmpty();
            softly.assertThat(sut.fileNameRegex()).isEmpty();
            softly.assertThat(sut.maxFileSize()).isEmpty();
            softly.assertThat(sut.deniesTagDeletion()).isFalse();
            softly.assertThat(sut.checksMembers()).isFalse();
            softly.assertThat(sut.preventsSecrets()).isFalse();
            softly.assertThat(sut.checksCommitter()).isFalse();
            softly.assertThat(sut.checksCommitterName()).isFalse();
            softly.assertThat(sut.rejectsUnsignedCommits()).isFalse();
            softly.assertThat(sut.rejectsNonDcoCommits()).isFalse();
        });
    }

    @Test
    void delete_shouldCallCoreDelete_whenCalled() throws IOException {
        sut(rule(3L)).delete();

        verify(gitLab.projectPushRules()).delete(ID);
    }

    @Test
    void refresh_shouldReturnLoadedRules_whenPresent() throws IOException {
        when(gitLab.projectPushRules().get(ID)).thenReturn(fullRule(3L));

        final PushRules refreshed = sut(rule(3L)).refresh();

        assertThat(refreshed.commitMessageRegex()).contains("^JIRA-\\d+");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.projectPushRules().get(ID)).thenThrow(mock(GitLabNotFoundException.class));
        final PushRules sut = sut(rule(3L));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabProjectPushRule record = rule(3L);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
