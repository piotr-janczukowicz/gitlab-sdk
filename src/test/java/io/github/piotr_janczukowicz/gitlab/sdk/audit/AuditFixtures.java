package io.github.piotr_janczukowicz.gitlab.sdk.audit;

import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAuditEvent;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAuditEventBuilder;
import io.github.piotr_janczukowicz.gitlab.pagination.GitLabPage;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Stream;

final class AuditFixtures {

    static final Instant CREATED_AT = Instant.parse("2020-05-26T22:55:04.230Z");
    static final String EVENT_NAME = "illustrative_event_name";

    private AuditFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static GitLabAuditEvent event(final long id) {
        return GitLabAuditEventBuilder.builder()
                .id(id)
                .authorId(1L)
                .entityId(7L)
                .entityType("Project")
                .eventName(EVENT_NAME)
                .details(Map.of(
                        "change", "prevent merge request approval from committers",
                        "from", "",
                        "to", "true"))
                .createdAt(CREATED_AT)
                .build();
    }

    static GitLabAuditEvent bareEvent(final long id) {
        return GitLabAuditEventBuilder.builder().id(id).build();
    }

    @SuppressWarnings("unchecked")
    static GitLabPage<GitLabAuditEvent> page(final GitLabAuditEvent... items) {
        return mock(
                GitLabPage.class,
                invocation -> "stream".equals(invocation.getMethod().getName()) ? Stream.of(items) : null);
    }
}
