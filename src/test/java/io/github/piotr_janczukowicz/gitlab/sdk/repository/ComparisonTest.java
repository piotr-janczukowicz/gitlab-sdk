package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiff;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiffBuilder;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabCompare;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabCompareBuilder;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ComparisonTest {
    @Test
    void accessors_shouldExposeValues_whenResponseIsComplete() {
        final GitLabCommit commit = GitLabCommitBuilder.builder().id("c1").build();
        final GitLabDiff diff = GitLabDiffBuilder.builder().newPath("a.txt").build();
        final GitLabCompare response = GitLabCompareBuilder.builder()
                .commit(commit)
                .commits(List.of(commit))
                .diffs(List.of(diff))
                .compareTimeout(true)
                .compareSameRef(true)
                .webUrl("https://gitlab.example.com/compare")
                .build();

        final Comparison sut = new Comparison(response);

        assertSoftly(softly -> {
            softly.assertThat(sut.commit()).contains(commit);
            softly.assertThat(sut.commits()).containsExactly(commit);
            softly.assertThat(sut.diffs()).containsExactly(diff);
            softly.assertThat(sut.isTimedOut()).isTrue();
            softly.assertThat(sut.isSameRef()).isTrue();
            softly.assertThat(sut.webUrl()).contains("https://gitlab.example.com/compare");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void accessors_shouldReturnEmptyValues_whenResponseHasNoFields() {
        final Comparison sut = new Comparison(GitLabCompareBuilder.builder().build());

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
