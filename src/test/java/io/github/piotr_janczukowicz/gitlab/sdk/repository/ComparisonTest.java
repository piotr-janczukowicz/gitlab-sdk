package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiff;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiffBuilder;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabCompare;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabCompareBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.code.Commit;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ComparisonTest {

    private final Project project = GitLabSdk.of(mock(GitLab.class)).project("my-group/demo");

    @Test
    void accessors_shouldExposeValues_whenResponseIsComplete() {
        final GitLabCommit commit = GitLabCommitBuilder.builder().id("c1").build();
        final GitLabCommit withoutSha =
                GitLabCommitBuilder.builder().title("lost").build();
        final GitLabDiff diff = GitLabDiffBuilder.builder().newPath("a.txt").build();
        final GitLabCompare response = GitLabCompareBuilder.builder()
                .commit(commit)
                .commits(List.of(commit, withoutSha))
                .diffs(List.of(diff))
                .compareTimeout(true)
                .compareSameRef(true)
                .webUrl("https://gitlab.example.com/compare")
                .build();

        final Comparison sut = new Comparison(project, response);

        assertSoftly(softly -> {
            softly.assertThat(sut.project()).isSameAs(project);
            softly.assertThat(sut.commit().map(Commit::sha)).contains("c1");
            softly.assertThat(sut.commit().map(Commit::project)).containsSame(project);
            softly.assertThat(sut.commits()).extracting(Commit::sha).containsExactly("c1");
            softly.assertThat(sut.diffs()).containsExactly(diff);
            softly.assertThat(sut.isTimedOut()).isTrue();
            softly.assertThat(sut.isSameRef()).isTrue();
            softly.assertThat(sut.webUrl()).contains("https://gitlab.example.com/compare");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void accessors_shouldReturnEmptyValues_whenResponseHasNoFields() {
        final Comparison sut =
                new Comparison(project, GitLabCompareBuilder.builder().build());

        assertSoftly(softly -> {
            softly.assertThat(sut.commit()).isEmpty();
            softly.assertThat(sut.commits()).isEmpty();
            softly.assertThat(sut.diffs()).isEmpty();
            softly.assertThat(sut.isTimedOut()).isFalse();
            softly.assertThat(sut.isSameRef()).isFalse();
            softly.assertThat(sut.webUrl()).isEmpty();
        });
    }
}
