package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.commit;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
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
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetail;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetailBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.http.MultipartFormData;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class CommitDraftTest {

    private static final String ID = "my-group/my-project";
    private static final String ACTION_PART = "name=\"actions[][action]\"";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final CommitDraft sut = project.newCommit("feature", "Change things");

    private static String bodyOf(final MultipartFormData form) {
        return form.body().mapBytes(bytes -> new String(bytes, StandardCharsets.UTF_8), () -> "");
    }

    private static int count(final String body, final String part) {
        return body.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    @Test
    void send_shouldPostEveryActionInOrder_whenDraftHasSeveralActions() throws IOException {
        final GitLabCommitDetail created = commit("abc123", "Change things");
        when(gitLab.commits().createCommits(eq(ID), any(MultipartFormData.class)))
                .thenReturn(created);

        final Commit result = sut.createFile("a.txt", "hello")
                .createFile("b.bin", new byte[] {0, -1, 10, 13})
                .updateFile("c.txt", "new")
                .updateFile("d.bin", new byte[] {1, 2})
                .deleteFile("e.txt")
                .moveFile("f.txt", "g.txt")
                .send();

        final ArgumentCaptor<MultipartFormData> form = ArgumentCaptor.forClass(MultipartFormData.class);
        verify(gitLab.commits()).createCommits(eq(ID), form.capture());
        final String body = bodyOf(form.getValue());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(result.project()).isSameAs(project);
            softly.assertThat(body)
                    .containsSubsequence(
                            "name=\"branch\"",
                            "feature",
                            "name=\"commit_message\"",
                            "Change things",
                            ACTION_PART,
                            "create",
                            "a.txt",
                            "hello",
                            ACTION_PART,
                            "create",
                            "b.bin",
                            "AP8KDQ==",
                            ACTION_PART,
                            "update",
                            "c.txt",
                            "new",
                            ACTION_PART,
                            "update",
                            "d.bin",
                            "AQI=",
                            ACTION_PART,
                            "delete",
                            "e.txt",
                            ACTION_PART,
                            "move",
                            "g.txt",
                            "name=\"actions[][previous_path]\"",
                            "f.txt");
            softly.assertThat(count(body, ACTION_PART)).isEqualTo(6);
            softly.assertThat(count(body, "name=\"actions[][encoding]\"")).isEqualTo(2);
            softly.assertThat(count(body, "name=\"actions[][content]\"")).isEqualTo(4);
        });
    }

    @Test
    void send_shouldCreateANewCommitEachTime_whenCalledTwice() throws IOException {
        when(gitLab.commits().createCommits(eq(ID), any(MultipartFormData.class)))
                .thenReturn(commit("abc123", "Change things"));
        sut.deleteFile("a.txt");

        sut.send();
        sut.send();

        final ArgumentCaptor<MultipartFormData> form = ArgumentCaptor.forClass(MultipartFormData.class);
        verify(gitLab.commits(), times(2)).createCommits(eq(ID), form.capture());
        assertThat(bodyOf(form.getAllValues().get(0)).replaceAll("----[0-9a-f]+", "B"))
                .isEqualTo(bodyOf(form.getAllValues().get(1)).replaceAll("----[0-9a-f]+", "B"));
    }

    @Test
    void send_shouldGroupFieldsPerAction_whenDraftHasCreateUpdateAndMove() throws IOException {
        when(gitLab.commits().createCommits(eq(ID), any(MultipartFormData.class)))
                .thenReturn(commit("abc123", "Change things"));

        sut.createFile("a.txt", "hello")
                .updateFile("b.bin", new byte[] {1, 2})
                .moveFile("c.txt", "d.txt")
                .send();

        final ArgumentCaptor<MultipartFormData> form = ArgumentCaptor.forClass(MultipartFormData.class);
        verify(gitLab.commits()).createCommits(eq(ID), form.capture());
        final String body = bodyOf(form.getValue());
        final String[] chunks =
                body.substring(body.indexOf(ACTION_PART)).split(java.util.regex.Pattern.quote(ACTION_PART));
        assertSoftly(softly -> {
            softly.assertThat(chunks).hasSize(4);
            softly.assertThat(chunks[1])
                    .containsSubsequence("create", "actions[][file_path]", "a.txt", "actions[][content]", "hello")
                    .doesNotContain("previous_path")
                    .doesNotContain("encoding");
            softly.assertThat(chunks[2])
                    .containsSubsequence(
                            "update",
                            "actions[][file_path]",
                            "b.bin",
                            "actions[][encoding]",
                            "base64",
                            "actions[][content]",
                            "AQI=")
                    .doesNotContain("previous_path");
            softly.assertThat(chunks[3])
                    .containsSubsequence("move", "actions[][file_path]", "d.txt", "actions[][previous_path]", "c.txt")
                    .doesNotContain("content")
                    .doesNotContain("encoding");
        });
    }

    @Test
    void send_shouldThrowIllegalStateException_whenDraftHasNoAction() throws IOException {
        final Throwable thrown = catchThrowable(sut::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("at least one file change");
        verify(gitLab.commits(), never()).createCommits(any(), any());
    }

    @Test
    void send_shouldThrowIllegalStateException_whenGitLabAnswersWithoutId() throws IOException {
        when(gitLab.commits().createCommits(eq(ID), any(MultipartFormData.class)))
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
