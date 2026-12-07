package io.github.piotr_janczukowicz.gitlab.sdk.releases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStats;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStatsBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRelease;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.GroupMilestone;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ReleaseFieldsTest {

    private static Release sut(final GitLabRelease response) {
        return new Release(GitLabSdk.of(mock(GitLab.class)).project("1"), response);
    }

    @Test
    void milestones_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabRelease response = mock(GitLabRelease.class);
        final List<GitLabMilestoneWithStats> value = List.of(GitLabMilestoneWithStatsBuilder.builder()
                .id(3L)
                .iid(1L)
                .groupId(4L)
                .title("v1")
                .build());
        when(response.milestones()).thenReturn(value);
        assertThat(sut(response).milestones())
                .singleElement()
                .isInstanceOfSatisfying(
                        GroupMilestone.class,
                        milestone -> assertThat(milestone.group().id()).isEqualTo("4"));
    }

    @Test
    void milestones_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabRelease response = mock(GitLabRelease.class);
        when(response.milestones()).thenReturn(null);
        assertThat(sut(response).milestones()).isEmpty();
    }
}
