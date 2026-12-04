package io.github.piotr_janczukowicz.gitlab.sdk.schedules;

import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.schedule;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.variable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiVariable;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVariableType;
import io.github.piotr_janczukowicz.gitlab.api.pipelineschedules.GitLabProjectPipelineSchedulesUpdateVariablePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class ScheduleVariableUpdateTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final PipelineSchedule schedule =
            new PipelineSchedule(GitLabSdk.of(gitLab).project(ID), schedule(7));

    private ScheduleVariable sut(final GitLabCiVariable response) {
        return new ScheduleVariable(schedule, response);
    }

    @Test
    void update_shouldThrowIllegalStateException_whenNothingSet() {
        final ScheduleVariableUpdate sut = sut(variable("K", "v")).update();

        final Throwable thrown = catchThrowable(sut::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab.pipelineSchedules());
    }

    @Test
    void update_shouldSendOnlyValueAndKeyAsPathSegment_whenValueSet() throws IOException {
        when(gitLab.pipelineSchedules().updateVariable(eq(ID), eq(7L), eq("K"), any()))
                .thenReturn(variable("K", "n"));

        final ScheduleVariable result =
                sut(variable("K", "v")).update().value("n").send();

        final ArgumentCaptor<GitLabProjectPipelineSchedulesUpdateVariablePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectPipelineSchedulesUpdateVariablePayload.class);
        verify(gitLab.pipelineSchedules()).updateVariable(eq(ID), eq(7L), eq("K"), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().value()).isEqualTo("n");
            softly.assertThat(payload.getValue().variableType()).isNull();
            softly.assertThat(result.value()).contains("n");
        });
    }

    @Test
    void update_shouldSendTypeAndEmptyValue_whenBothSet() throws IOException {
        when(gitLab.pipelineSchedules().updateVariable(eq(ID), eq(7L), eq("K"), any()))
                .thenReturn(variable("K", ""));

        sut(variable("K", "v")).update().value("").type(GitLabVariableType.FILE).send();

        final ArgumentCaptor<GitLabProjectPipelineSchedulesUpdateVariablePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectPipelineSchedulesUpdateVariablePayload.class);
        verify(gitLab.pipelineSchedules()).updateVariable(eq(ID), eq(7L), eq("K"), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().value()).isEmpty();
            softly.assertThat(payload.getValue().variableType()).isEqualTo(GitLabVariableType.FILE);
        });
    }

    @Test
    void update_shouldThrowNullPointerException_whenArgumentIsNull() {
        final ScheduleVariableUpdate sut = sut(variable("K", "v")).update();

        assertSoftly(softly -> {
            softly.assertThat(catchThrowable(() -> sut.value(null))).isInstanceOf(NullPointerException.class);
            softly.assertThat(catchThrowable(() -> sut.type(null))).isInstanceOf(NullPointerException.class);
            softly.assertThat(catchThrowable(() -> new ScheduleVariableUpdate(null)))
                    .isInstanceOf(NullPointerException.class);
        });
    }
}
