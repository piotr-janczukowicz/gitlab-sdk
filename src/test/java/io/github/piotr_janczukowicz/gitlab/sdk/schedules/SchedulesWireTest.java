package io.github.piotr_janczukowicz.gitlab.sdk.schedules;

import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.fullSchedule;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.schedule;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.trigger;
import static io.github.piotr_janczukowicz.gitlab.sdk.schedules.SchedulesFixtures.variable;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVariableType;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class SchedulesWireTest {

    private static final String S = "/projects/42/pipeline_schedules/9";
    private static final String T = "/projects/42/triggers/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "PipelineSchedule.lastPipeline()",
                        "/projects/42/pipelines/55",
                        sdk -> new PipelineSchedule(sdk.project("42"), fullSchedule(9)).lastPipeline()),
                post(
                        "PipelineSchedule.takeOwnership()",
                        S + "/take_ownership",
                        sdk -> scheduleOf(sdk).takeOwnership()),
                post(
                        "PipelineSchedule.play()",
                        S + "/play",
                        sdk -> scheduleOf(sdk).play()),
                post(
                        "PipelineSchedule.createVariable(key, value)",
                        S + "/variables",
                        sdk -> scheduleOf(sdk).createVariable("KEY", "value")),
                post(
                        "PipelineSchedule.createVariable(key, value, type)",
                        S + "/variables",
                        sdk -> scheduleOf(sdk).createVariable("KEY", "value", GitLabVariableType.ENV_VAR)),
                get(
                        "PipelineSchedule.variable(key)",
                        S + "/variables/KEY",
                        sdk -> scheduleOf(sdk).variable("KEY")),
                delete("PipelineSchedule.delete()", S, sdk -> scheduleOf(sdk).delete()),
                get("PipelineSchedule.refresh()", S, sdk -> scheduleOf(sdk).refresh()),
                put(
                        "PipelineScheduleUpdate.send()",
                        S,
                        sdk -> scheduleOf(sdk).update().description("nightly").send()),
                delete("PipelineTrigger.delete()", T, sdk -> triggerOf(sdk).delete()),
                get("PipelineTrigger.refresh()", T, sdk -> triggerOf(sdk).refresh()),
                put(
                        "PipelineTriggerUpdate.send()",
                        T,
                        sdk -> triggerOf(sdk)
                                .update()
                                .description("description")
                                .send()),
                delete(
                        "ScheduleVariable.delete()",
                        S + "/variables/KEY",
                        sdk -> variableOf(sdk).delete()),
                get(
                        "ScheduleVariable.refresh()",
                        S + "/variables/KEY",
                        sdk -> variableOf(sdk).refresh()),
                put(
                        "ScheduleVariableUpdate.send()",
                        S + "/variables/KEY",
                        sdk -> variableOf(sdk).update().value("other").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static PipelineSchedule scheduleOf(final GitLabSdk sdk) {
        return new PipelineSchedule(sdk.project("42"), schedule(9));
    }

    private static PipelineTrigger triggerOf(final GitLabSdk sdk) {
        return new PipelineTrigger(sdk.project("42"), trigger(9));
    }

    private static ScheduleVariable variableOf(final GitLabSdk sdk) {
        return new ScheduleVariable(scheduleOf(sdk), variable("KEY", "value"));
    }
}
