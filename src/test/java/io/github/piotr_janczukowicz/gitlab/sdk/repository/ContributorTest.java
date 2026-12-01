package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabContributor;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabContributorBuilder;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class ContributorTest {
    @Test
    void accessors_shouldExposeValues_whenResponseIsComplete() {
        final GitLabContributor response = GitLabContributorBuilder.builder()
                .name("Ada")
                .email("ada@example.com")
                .commits(3)
                .additions(10)
                .deletions(2)
                .build();

        final Contributor sut = new Contributor(response);

        assertSoftly(softly -> {
            softly.assertThat(sut.name()).isEqualTo("Ada");
            softly.assertThat(sut.email()).isEqualTo("ada@example.com");
            softly.assertThat(sut.commits()).isEqualTo(3);
            softly.assertThat(sut.additions()).isEqualTo(10);
            softly.assertThat(sut.deletions()).isEqualTo(2);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void accessors_shouldThrowNullPointerException_whenFieldIsMissing() {
        final Contributor sut =
                new Contributor(GitLabContributorBuilder.builder().build());

        assertSoftly(softly -> {
            softly.assertThatThrownBy(sut::name).isInstanceOf(NullPointerException.class);
            softly.assertThatThrownBy(sut::email).isInstanceOf(NullPointerException.class);
            softly.assertThatThrownBy(sut::commits).isInstanceOf(NullPointerException.class);
            softly.assertThatThrownBy(sut::additions).isInstanceOf(NullPointerException.class);
            softly.assertThatThrownBy(sut::deletions).isInstanceOf(NullPointerException.class);
        });
    }
}
