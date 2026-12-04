package io.github.piotr_janczukowicz.gitlab.sdk.releases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStats;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRelease;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ReleaseFieldsTest {

    private static Release sut(final GitLabRelease response) {
        return new Release(mock(Project.class), response);
    }

    @Test
    void milestones_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabRelease response = mock(GitLabRelease.class);
        final List<GitLabMilestoneWithStats> value = List.of(mock(GitLabMilestoneWithStats.class));
        when(response.milestones()).thenReturn(value);
        assertThat(sut(response).milestones()).isEqualTo(value);
    }

    @Test
    void milestones_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabRelease response = mock(GitLabRelease.class);
        when(response.milestones()).thenReturn(null);
        assertThat(sut(response).milestones()).isEmpty();
    }
}
