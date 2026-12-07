package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssueState;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabNote;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssue;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetails;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetailsLinks;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueLinks;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueSeverity;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueType;
import io.github.piotr_janczukowicz.gitlab.api.notes.GitLabIssueNoteWithCommandSummary;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Converts the issue and note records that the create, read and update calls return to the records the SDK keeps.
 *
 * <p>GitLab describes these answers with their own schemas, each the list record plus one field, and the conversion
 * leaves that field out: an issue's {@code lock_version}, which no issue request accepts, and a created note's
 * {@code summary}, the messages of its quick actions.
 */
public final class IssueResponses {

    private IssueResponses() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Converts the detailed issue record to the issue record, leaving out {@code lockVersion}.
     *
     * @param details the detailed record
     * @return the issue record with the same values apart from {@code lockVersion}
     * @throws NullPointerException if {@code details} is {@code null}
     */
    public static GitLabIssue issue(final GitLabIssueDetails details) {
        requireNonNull(details, "details");
        return new GitLabIssue(
                details.id(),
                details.iid(),
                details.projectId(),
                details.title(),
                details.description(),
                convert(details.state(), GitLabIssueState::of),
                details.createdAt(),
                details.updatedAt(),
                details.closedAt(),
                details.closedBy(),
                details.labels(),
                details.milestone(),
                details.assignees(),
                details.author(),
                convert(details.type() == null ? null : details.type().value(), GitLabIssueType::of),
                details.assignee(),
                details.userNotesCount(),
                details.mergeRequestsCount(),
                details.upvotes(),
                details.downvotes(),
                details.startDate(),
                details.dueDate(),
                details.confidential(),
                details.discussionLocked(),
                details.issueType(),
                details.webUrl(),
                details.timeStats(),
                details.taskCompletionStatus(),
                details.weight(),
                details.blockingIssuesCount(),
                details.hasTasks(),
                details.taskStatus(),
                links(details.links()),
                details.references(),
                convert(details.severity() == null ? null : details.severity().value(), GitLabIssueSeverity::of),
                details.subscribed(),
                details.movedToId(),
                details.imported(),
                details.importedFrom(),
                details.serviceDeskReplyTo(),
                details.epicIid(),
                details.epic(),
                details.iteration(),
                details.healthStatus());
    }

    /**
     * Converts the record of a created issue note to the note record, leaving out the quick-action {@code summary}.
     *
     * @param created the created note, with the quick-action summary
     * @return the note record with the same values apart from {@code summary}
     * @throws NullPointerException if {@code created} is {@code null}
     */
    public static GitLabNote note(final GitLabIssueNoteWithCommandSummary created) {
        requireNonNull(created, "created");
        return new GitLabNote(
                created.id(),
                created.type(),
                created.body(),
                created.author(),
                created.createdAt(),
                created.updatedAt(),
                created.system(),
                created.noteableId(),
                created.noteableType(),
                created.projectId(),
                created.commitId(),
                created.position(),
                created.resolvable(),
                created.resolved(),
                created.resolvedBy(),
                created.resolvedAt(),
                created.suggestions(),
                created.confidential(),
                created.internal(),
                created.imported(),
                created.importedFrom(),
                created.noteableIid(),
                created.commandsChanges());
    }

    private static @Nullable GitLabIssueLinks links(final @Nullable GitLabIssueDetailsLinks links) {
        if (links == null) {
            return null;
        }
        return new GitLabIssueLinks(
                links.self(), links.notes(), links.awardEmoji(), links.project(), links.closedAsDuplicateOf());
    }

    private static <T> @Nullable T convert(final @Nullable String value, final Function<String, T> resolver) {
        return value == null ? null : resolver.apply(value);
    }
}
