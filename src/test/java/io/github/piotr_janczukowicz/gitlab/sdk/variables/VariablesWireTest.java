package io.github.piotr_janczukowicz.gitlab.sdk.variables;

import static io.github.piotr_janczukowicz.gitlab.sdk.variables.VariablesFixtures.variable;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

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
class VariablesWireTest {

    private static final String V = "/projects/42/variables/KEY";
    private static final String GV = "/groups/7/variables/KEY";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                delete("Variable.delete()", V, sdk -> variableOf(sdk).delete()),
                get("Variable.refresh()", V, sdk -> variableOf(sdk).refresh()),
                put(
                        "VariableUpdate.send()",
                        V,
                        sdk -> variableOf(sdk).update().value("other").send()),
                delete("GroupVariable.delete()", GV, sdk -> groupVariable(sdk).delete()),
                get("GroupVariable.refresh()", GV, sdk -> groupVariable(sdk).refresh()),
                put(
                        "GroupVariableUpdate.send()",
                        GV,
                        sdk -> groupVariable(sdk).update().value("other").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Variable variableOf(final GitLabSdk sdk) {
        return new Variable(sdk.project("42"), variable("KEY", "value"));
    }

    private static GroupVariable groupVariable(final GitLabSdk sdk) {
        return new GroupVariable(sdk.group("7"), variable("KEY", "value"));
    }
}
