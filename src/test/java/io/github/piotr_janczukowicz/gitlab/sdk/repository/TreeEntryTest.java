package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabTreeObject;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabTreeObjectBuilder;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class TreeEntryTest {
    @Test
    void accessors_shouldExposeValues_whenResponseIsComplete() {
        final GitLabCommit last = GitLabCommitBuilder.builder().id("c1").build();
        final GitLabTreeObject response = GitLabTreeObjectBuilder.builder()
                .id("sha")
                .name("src")
                .path("a/src")
                .mode("040000")
                .type("tree")
                .lastCommit(last)
                .build();

        final TreeEntry sut = new TreeEntry(response);

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).contains("sha");
            softly.assertThat(sut.name()).isEqualTo("src");
            softly.assertThat(sut.path()).isEqualTo("a/src");
            softly.assertThat(sut.mode()).contains("040000");
            softly.assertThat(sut.isDirectory()).isTrue();
            softly.assertThat(sut.isFile()).isFalse();
            softly.assertThat(sut.lastCommit()).contains(last);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void accessors_shouldBeFileAndEmptyOptionals_whenTypeIsBlobAndFieldsAreMissing() {
        final TreeEntry sut =
                new TreeEntry(GitLabTreeObjectBuilder.builder().type("blob").build());

        assertSoftly(softly -> {
            softly.assertThat(sut.isFile()).isTrue();
            softly.assertThat(sut.isDirectory()).isFalse();
            softly.assertThat(sut.id()).isEmpty();
            softly.assertThat(sut.mode()).isEmpty();
            softly.assertThat(sut.lastCommit()).isEmpty();
        });
    }

    @Test
    void accessors_shouldBeNeitherFileNorDirectory_whenTypeIsSubmodule() {
        final TreeEntry sut =
                new TreeEntry(GitLabTreeObjectBuilder.builder().type("commit").build());

        assertSoftly(softly -> {
            softly.assertThat(sut.isFile()).isFalse();
            softly.assertThat(sut.isDirectory()).isFalse();
        });
    }

    @Test
    void accessors_shouldThrowNullPointerException_whenPathOrNameIsMissing() {
        final TreeEntry sut = new TreeEntry(GitLabTreeObjectBuilder.builder().build());

        assertSoftly(softly -> {
            softly.assertThatThrownBy(sut::path).isInstanceOf(NullPointerException.class);
            softly.assertThatThrownBy(sut::name).isInstanceOf(NullPointerException.class);
        });
    }
}
