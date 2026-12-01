package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabBlameRange;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabBlameRangeBuilder;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabBlameRangeCommitBuilder;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class BlameRangeTest {
    @Test
    void accessors_shouldExposeValues_whenResponseIsComplete() {
        final GitLabBlameRange response = GitLabBlameRangeBuilder.builder()
                .commit(GitLabBlameRangeCommitBuilder.builder().id("c1").build())
                .lines(List.of("a", "b"))
                .build();

        final BlameRange sut = new BlameRange(response);

        assertSoftly(softly -> {
            softly.assertThat(sut.commit().id()).isEqualTo("c1");
            softly.assertThat(sut.lines()).containsExactly("a", "b");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void accessors_shouldHaveNoLinesAndThrowNullPointerExceptionOnCommit_whenResponseHasNoFields() {
        final BlameRange sut = new BlameRange(GitLabBlameRangeBuilder.builder().build());

        assertThat(sut.lines()).isEmpty();
        assertThatThrownBy(sut::commit).isInstanceOf(NullPointerException.class);
    }
}
