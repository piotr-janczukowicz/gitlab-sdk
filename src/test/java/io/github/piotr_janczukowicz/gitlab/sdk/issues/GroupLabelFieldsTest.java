package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupLabel;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupLabelFieldsTest {

    private static GroupLabel sut(final GitLabGroupLabel response) {
        return new GroupLabel(mock(Group.class), response);
    }

    @Test
    void isArchived_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabGroupLabel response = mock(GitLabGroupLabel.class);
        when(response.archived()).thenReturn(true);
        assertThat(sut(response).isArchived()).isTrue();
    }

    @Test
    void isArchived_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabGroupLabel response = mock(GitLabGroupLabel.class);
        when(response.archived()).thenReturn(null);
        assertThat(sut(response).isArchived()).isFalse();
    }
}
