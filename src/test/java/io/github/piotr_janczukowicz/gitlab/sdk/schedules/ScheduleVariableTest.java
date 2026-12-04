package io.github.piotr_janczukowicz.gitlab.sdk.schedules;

import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.SECRET;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.schedule;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.variable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiVariable;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiVariableBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVariableType;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class ScheduleVariableTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final PipelineSchedule schedule =
            new PipelineSchedule(GitLabSdk.of(gitLab).project(ID), schedule(7));

    private ScheduleVariable sut(final GitLabCiVariable response) {
        return new ScheduleVariable(schedule, response);
    }

    @Test
    void accessors_shouldReadResponse_whenSet() {
        final GitLabCiVariable response = GitLabCiVariableBuilder.builder()
                .key("K")
                .value(SECRET)
                .variableType(GitLabVariableType.FILE)
                .build();

        final ScheduleVariable sut = sut(response);

        assertSoftly(softly -> {
            softly.assertThat(sut.key()).isEqualTo("K");
            softly.assertThat(sut.value()).contains(SECRET);
            softly.assertThat(sut.type()).isEqualTo(GitLabVariableType.FILE);
            softly.assertThat(sut.schedule()).isSameAs(schedule);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void value_shouldBeEmpty_whenAbsent() {
        assertThat(sut(variable("K", null)).value()).isEmpty();
    }

    @Test
    void variableType_shouldExistInCoreEnums_whenLooped() {
        for (final GitLabVariableType type : GitLabVariableType.values()) {
            assertSoftly(softly -> {
                softly.assertThat(GitLabVariableType.valueOf(type.name()).value())
                        .isEqualTo(type.value());
                softly.assertThat(GitLabVariableType.valueOf(type.name()).value())
                        .isEqualTo(type.value());
            });
        }
    }

    @Test
    void delete_shouldCallCoreWithKey_whenCalled() throws IOException {
        sut(variable("K", "v")).delete();

        verify(gitLab.pipelineSchedules()).deleteVariable(ID, 7L, "K");
    }

    @Test
    void refresh_shouldReloadByKey_whenPresent() throws IOException {
        when(gitLab.pipelineSchedules().getVariable(ID, 7L, "K")).thenReturn(Optional.of(variable("K", "new")));

        final ScheduleVariable result = sut(variable("K", "v")).refresh();

        assertThat(result.value()).contains("new");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.pipelineSchedules().getVariable(ID, 7L, "K")).thenReturn(Optional.empty());
        final ScheduleVariable sut = sut(variable("K", "v"));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("K");
    }

    @Test
    void toString_shouldNotContainValue_whenPrinted() {
        final ScheduleVariable sut = sut(variable("K", SECRET));

        assertSoftly(softly -> {
            softly.assertThat(sut.toString()).doesNotContain(SECRET);
            softly.assertThat(sut.response().toString()).doesNotContain(SECRET);
        });
    }
}
