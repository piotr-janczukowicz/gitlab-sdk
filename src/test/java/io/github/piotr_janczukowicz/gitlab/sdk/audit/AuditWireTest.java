package io.github.piotr_janczukowicz.gitlab.sdk.audit;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;

import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class AuditWireTest {

    private static final Instant AFTER = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant BEFORE = Instant.parse("2026-02-01T00:00:00Z");

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "AuditEvents.all() of a project",
                        "/projects/42/audit_events",
                        sdk -> sdk.project("42").auditEvents().all()),
                get(
                        "AuditEvents.createdBetween(after, before) of a project",
                        "/projects/42/audit_events",
                        sdk -> sdk.project("42").auditEvents().createdBetween(AFTER, BEFORE)),
                get(
                        "AuditEvents.find(id) of a project",
                        "/projects/42/audit_events/9",
                        sdk -> sdk.project("42").auditEvents().find(9)),
                get(
                        "AuditEvents.all() of a group",
                        "/groups/7/audit_events",
                        sdk -> sdk.group("7").auditEvents().all()),
                get(
                        "AuditEvents.createdBetween(after, before) of a group",
                        "/groups/7/audit_events",
                        sdk -> sdk.group("7").auditEvents().createdBetween(AFTER, BEFORE)),
                get(
                        "AuditEvents.find(id) of a group",
                        "/groups/7/audit_events/9",
                        sdk -> sdk.group("7").auditEvents().find(9)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }
}
