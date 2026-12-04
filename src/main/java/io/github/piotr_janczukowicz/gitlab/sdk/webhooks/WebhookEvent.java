package io.github.piotr_janczukowicz.gitlab.sdk.webhooks;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonEmpty;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupHook;
import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupWebhooksUpdatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectwebhooks.GitLabProjectHook;
import io.github.piotr_janczukowicz.gitlab.api.projectwebhooks.GitLabProjectWebhooksUpdatePayloadBuilder;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * An event a webhook can be switched on for, limited to the events that GitLab lets both a project webhook and a group
 * webhook choose in a request. GitLab subscribes to an event with one flag per event, not with a value, so the client
 * has no enum for it. Other events need the client's payload records.
 */
public enum WebhookEvent {
    /** Push events. */
    PUSH,
    /** Tag push events. */
    TAG_PUSH,
    /** Issue events. */
    ISSUES,
    /** Comment events. */
    NOTE,
    /** Merge request events. */
    MERGE_REQUESTS,
    /** Job events. */
    JOB,
    /** Pipeline events. */
    PIPELINE,
    /** Wiki page events. */
    WIKI_PAGE,
    /** Release events. */
    RELEASES;

    boolean isOn(final GitLabProjectHook hook) {
        return isTrue(
                switch (this) {
                    case PUSH -> hook.pushEvents();
                    case TAG_PUSH -> hook.tagPushEvents();
                    case ISSUES -> hook.issuesEvents();
                    case NOTE -> hook.noteEvents();
                    case MERGE_REQUESTS -> hook.mergeRequestsEvents();
                    case JOB -> hook.jobEvents();
                    case PIPELINE -> hook.pipelineEvents();
                    case WIKI_PAGE -> hook.wikiPageEvents();
                    case RELEASES -> hook.releasesEvents();
                });
    }

    boolean isOn(final GitLabGroupHook hook) {
        return isTrue(
                switch (this) {
                    case PUSH -> hook.pushEvents();
                    case TAG_PUSH -> hook.tagPushEvents();
                    case ISSUES -> hook.issuesEvents();
                    case NOTE -> hook.noteEvents();
                    case MERGE_REQUESTS -> hook.mergeRequestsEvents();
                    case JOB -> hook.jobEvents();
                    case PIPELINE -> hook.pipelineEvents();
                    case WIKI_PAGE -> hook.wikiPageEvents();
                    case RELEASES -> hook.releasesEvents();
                });
    }

    void set(final GitLabProjectWebhooksUpdatePayloadBuilder payload, final boolean isOn) {
        switch (this) {
            case PUSH -> payload.pushEvents(isOn);
            case TAG_PUSH -> payload.tagPushEvents(isOn);
            case ISSUES -> payload.issuesEvents(isOn);
            case NOTE -> payload.noteEvents(isOn);
            case MERGE_REQUESTS -> payload.mergeRequestsEvents(isOn);
            case JOB -> payload.jobEvents(isOn);
            case PIPELINE -> payload.pipelineEvents(isOn);
            case WIKI_PAGE -> payload.wikiPageEvents(isOn);
            case RELEASES -> payload.releasesEvents(isOn);
        }
    }

    void set(final GitLabGroupWebhooksUpdatePayloadBuilder payload, final boolean isOn) {
        switch (this) {
            case PUSH -> payload.pushEvents(isOn);
            case TAG_PUSH -> payload.tagPushEvents(isOn);
            case ISSUES -> payload.issuesEvents(isOn);
            case NOTE -> payload.noteEvents(isOn);
            case MERGE_REQUESTS -> payload.mergeRequestsEvents(isOn);
            case JOB -> payload.jobEvents(isOn);
            case PIPELINE -> payload.pipelineEvents(isOn);
            case WIKI_PAGE -> payload.wikiPageEvents(isOn);
            case RELEASES -> payload.releasesEvents(isOn);
        }
    }

    static WebhookEvent[] requireEvents(final WebhookEvent... events) {
        requireNonEmpty(events, "events");
        for (final WebhookEvent event : events) {
            requireNonNull(event, "event");
        }
        return events;
    }

    static Set<WebhookEvent> requireEventSet(final Collection<WebhookEvent> events) {
        final Set<WebhookEvent> checked = EnumSet.noneOf(WebhookEvent.class);
        for (final WebhookEvent event : requireNonNull(events, "events")) {
            checked.add(requireNonNull(event, "event"));
        }
        return checked;
    }

    private static boolean isTrue(final @Nullable Boolean flag) {
        return Boolean.TRUE.equals(flag);
    }
}
