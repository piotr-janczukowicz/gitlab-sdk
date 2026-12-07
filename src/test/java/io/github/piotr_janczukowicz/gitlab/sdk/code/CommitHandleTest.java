package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.commit;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.diff;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetail;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiff;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class CommitHandleTest {

    private static final String ID = "my-group/my-project";
    private static final String SHA = "abcdef0123456789";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final GitLabCommit summary = GitLabCommitBuilder.builder()
            .id(SHA)
            .title("Fix it")
            .message("Fix it\n\nDetails")
            .createdAt(OffsetDateTime.parse("2026-01-02T03:04:05+01:00"))
            .build();

    @Test
    void accessors_shouldReturnSummaryValues_whenCommitIsAHandle() {
        final Commit handle = Internals.commitHandle(project, summary);

        final String sha = handle.sha();

        assertSoftly(softly -> {
            softly.assertThat(sha).isEqualTo(SHA);
            softly.assertThat(handle.project()).isSameAs(project);
            softly.assertThat(handle.title()).contains("Fix it");
            softly.assertThat(handle.message()).contains("Fix it\n\nDetails");
            softly.assertThat(handle.createdAt()).contains(Instant.parse("2026-01-02T02:04:05Z"));
        });
    }

    @Test
    void accessors_shouldBeEmpty_whenHandleSummaryHasNoValues() {
        final GitLabCommit bare = GitLabCommitBuilder.builder().id(SHA).build();
        final Commit handle = Internals.commitHandle(project, bare);

        final Optional<String> title = handle.title();

        assertSoftly(softly -> {
            softly.assertThat(title).isEmpty();
            softly.assertThat(handle.message()).isEmpty();
            softly.assertThat(handle.createdAt()).isEmpty();
        });
    }

    @Test
    void response_shouldThrowIllegalStateException_whenCommitIsAHandle() {
        final Commit handle = Internals.commitHandle(project, summary);

        final Throwable thrown = catchThrowable(handle::response);

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Commit " + SHA + " is not loaded; call find()");
    }

    @Test
    void find_shouldReturnLoadedCommit_whenGitLabHasIt() throws IOException {
        final GitLabCommitDetail loaded = commit(SHA, "Fix it");
        when(gitLab.commits().get(ID, SHA)).thenReturn(Optional.of(loaded));
        final Commit handle = Internals.commitHandle(project, summary);

        final Optional<Commit> found = handle.find();

        assertThat(found)
                .hasValueSatisfying(commit -> assertThat(commit.response()).isSameAs(loaded));
    }

    @Test
    void find_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.commits().get(ID, SHA)).thenReturn(Optional.empty());
        final Commit handle = Internals.commitHandle(project, summary);

        final Optional<Commit> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void diffs_shouldListBySha_whenCommitIsAHandle() throws IOException {
        final GitLabDiff first = diff("a.txt");
        when(gitLab.commits().listDiff(ID, SHA).stream()).thenReturn(Stream.of(first));
        final Commit handle = Internals.commitHandle(project, summary);

        final List<GitLabDiff> diffs = handle.diffs().toList();

        assertThat(diffs).containsExactly(first);
    }

    @Test
    void commitHandle_shouldMakeNoRequest_whenBuilt() {
        final GitLab client = mock(GitLab.class);
        final Project quiet = GitLabSdk.of(client).project(ID);

        final Commit handle = Internals.commitHandle(quiet, summary);

        assertThat(handle.sha()).isEqualTo(SHA);
        verifyNoInteractions(client);
    }

    @Test
    void commitHandle_shouldThrowNullPointerException_whenSummaryHasNoSha() {
        final GitLabCommit withoutSha =
                GitLabCommitBuilder.builder().title("Fix it").build();

        final Throwable thrown = catchThrowable(() -> Internals.commitHandle(project, withoutSha));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void find_shouldReturnLoadedCommit_whenCommitIsLoaded() throws IOException {
        final GitLabCommitDetail loaded = commit(SHA, "Fix it");
        when(gitLab.commits().get(ID, SHA)).thenReturn(Optional.of(loaded));
        final Commit sut = new Commit(project, commit(SHA, "Old"));

        final Optional<Commit> found = sut.find();

        assertThat(found.map(Commit::response)).containsSame(loaded);
    }
}
