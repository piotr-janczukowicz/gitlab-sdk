package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.commit;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsActionAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsPayload;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetail;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetailBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class CommitDraftTest {

    private static final String ID = "my-group/my-project";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final CommitDraft sut = project.newCommit("feature", "Change things");

    @Test
    void send_shouldPostEveryActionInOrder_whenDraftHasSeveralActions() throws IOException {
        final GitLabCommitDetail created = commit("abc123", "Change things");
        when(gitLab.commits().createCommits(eq(ID), any(GitLabProjectCommitsCreateCommitsPayload.class)))
                .thenReturn(created);

        final Commit result = sut.createFile("a.txt", "hello")
                .createFile("b.bin", new byte[] {0, -1, 10, 13})
                .updateFile("c.txt", "new")
                .updateFile("d.bin", new byte[] {1, 2})
                .deleteFile("e.txt")
                .moveFile("f.txt", "g.txt")
                .send();

        final ArgumentCaptor<GitLabProjectCommitsCreateCommitsPayload> payload =
                ArgumentCaptor.forClass(GitLabProjectCommitsCreateCommitsPayload.class);
        verify(gitLab.commits()).createCommits(eq(ID), payload.capture());
        final GitLabProjectCommitsCreateCommitsPayload sent = payload.getValue();
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(result.project()).isSameAs(project);
            softly.assertThat(sent.branch()).isEqualTo("feature");
            softly.assertThat(sent.commitMessage()).isEqualTo("Change things");
            softly.assertThat(sent.actions())
                    .extracting(
                            GitLabProjectCommitsCreateCommitsAction::action,
                            GitLabProjectCommitsCreateCommitsAction::filePath,
                            GitLabProjectCommitsCreateCommitsAction::content,
                            GitLabProjectCommitsCreateCommitsAction::previousPath)
                    .containsExactly(
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.CREATE, "a.txt", "hello", null),
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.CREATE, "b.bin", "AP8KDQ==", null),
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.UPDATE, "c.txt", "new", null),
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.UPDATE, "d.bin", "AQI=", null),
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.DELETE, "e.txt", null, null),
                            tuple(GitLabProjectCommitsCreateCommitsActionAction.MOVE, "g.txt", null, "f.txt"));
            softly.assertThat(sent)
                    .hasNoNullFieldsOrPropertiesExcept(
                            "allowEmpty",
                            "authorEmail",
                            "authorName",
                            "force",
                            "startBranch",
                            "startProject",
                            "startSha",
                            "stats");
        });
    }

    @Test
    void send_shouldCreateANewCommitEachTime_whenCalledTwice() throws IOException {
        when(gitLab.commits().createCommits(eq(ID), any(GitLabProjectCommitsCreateCommitsPayload.class)))
                .thenReturn(commit("abc123", "Change things"));
        sut.deleteFile("a.txt");

        sut.send();
        sut.send();

        final ArgumentCaptor<GitLabProjectCommitsCreateCommitsPayload> payload =
                ArgumentCaptor.forClass(GitLabProjectCommitsCreateCommitsPayload.class);
        verify(gitLab.commits(), times(2)).createCommits(eq(ID), payload.capture());
        assertThat(payload.getAllValues().getFirst())
                .isEqualTo(payload.getAllValues().getLast());
    }

    @Test
    void send_shouldThrowIllegalStateException_whenDraftHasNoAction() throws IOException {
        final Throwable thrown = catchThrowable(sut::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("at least one file change");
        verify(gitLab.commits(), never()).createCommits(any(), any());
    }

    @Test
    void send_shouldThrowIllegalStateException_whenGitLabAnswersWithoutId() throws IOException {
        when(gitLab.commits().createCommits(eq(ID), any(GitLabProjectCommitsCreateCommitsPayload.class)))
                .thenReturn(GitLabCommitDetailBuilder.builder().build());

        final Throwable thrown = catchThrowable(() -> sut.deleteFile("a.txt").send());

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("id");
    }

    @Test
    void createFile_shouldThrowNullPointerException_whenContentIsNull() {
        final Throwable text = catchThrowable(() -> sut.createFile("a.txt", (String) null));
        final Throwable bytes = catchThrowable(() -> sut.createFile("a.txt", (byte[]) null));
        final Throwable updateText = catchThrowable(() -> sut.updateFile("a.txt", (String) null));
        final Throwable updateBytes = catchThrowable(() -> sut.updateFile("a.txt", (byte[]) null));

        assertSoftly(softly -> {
            softly.assertThat(text).isInstanceOf(NullPointerException.class);
            softly.assertThat(bytes).isInstanceOf(NullPointerException.class);
            softly.assertThat(updateText).isInstanceOf(NullPointerException.class);
            softly.assertThat(updateBytes).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void send_shouldThrowIllegalStateException_whenOnlyInvalidActionsWereTried() throws IOException {
        catchThrowable(() -> sut.createFile("a.txt", (String) null));

        final Throwable thrown = catchThrowable(sut::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verify(gitLab.commits(), never()).createCommits(any(), any());
    }

    @Test
    void createFile_shouldThrowIllegalArgumentException_whenPathIsBlank() {
        final Throwable create = catchThrowable(() -> sut.createFile(" ", "x"));
        final Throwable delete = catchThrowable(() -> sut.deleteFile(" "));
        final Throwable move = catchThrowable(() -> sut.moveFile(" ", "b"));

        assertSoftly(softly -> {
            softly.assertThat(create).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(delete).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(move).isInstanceOf(IllegalArgumentException.class);
        });
    }

    @Test
    void newCommit_shouldThrowBeforeAnyRequest_whenBranchOrMessageIsInvalid() throws IOException {
        final Throwable nullBranch = catchThrowable(() -> project.newCommit(null, "m"));
        final Throwable blankBranch = catchThrowable(() -> project.newCommit(" ", "m"));
        final Throwable nullMessage = catchThrowable(() -> project.newCommit("b", null));
        final Throwable blankMessage = catchThrowable(() -> project.newCommit("b", " "));

        assertSoftly(softly -> {
            softly.assertThat(nullBranch).isInstanceOf(NullPointerException.class);
            softly.assertThat(blankBranch).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(nullMessage).isInstanceOf(NullPointerException.class);
            softly.assertThat(blankMessage).isInstanceOf(IllegalArgumentException.class);
        });
        verify(gitLab.commits(), never()).createCommits(any(), any());
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenProjectIsNull() {
        final Throwable thrown = catchThrowable(() -> new CommitDraft(null, "b", "m"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
