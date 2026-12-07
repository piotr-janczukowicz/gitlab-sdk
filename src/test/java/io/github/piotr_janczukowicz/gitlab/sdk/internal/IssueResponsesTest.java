package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabEpicBaseEntityBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssuableReferencesBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssuableTimeStatsBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssueState;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIterationBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabNote;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabTaskCompletionStatusBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssue;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetails;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetailsBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetailsLinksBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetailsSeverity;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueDetailsType;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueSeverity;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueType;
import io.github.piotr_janczukowicz.gitlab.api.notes.GitLabIssueNoteWithCommandSummary;
import io.github.piotr_janczukowicz.gitlab.api.notes.GitLabIssueNoteWithCommandSummaryBuilder;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@UnitTest
class IssueResponsesTest {

    private static final Instant MOMENT = Instant.parse("2026-12-01T10:00:00Z");
    private static final GitLabUserBasic USER =
            GitLabUserBasicBuilder.builder().id(3L).build();

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<IssueResponses> constructor = IssueResponses.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void issue_shouldCopyEveryValue_whenDetailsAreFilled() {
        final GitLabIssueDetails details = GitLabIssueDetailsBuilder.builder()
                .id(1L)
                .iid(2L)
                .projectId(4L)
                .title("Broken")
                .description("Text")
                .state("closed")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .closedAt(MOMENT)
                .closedBy(USER)
                .labels(List.of("bug"))
                .milestone(GitLabMilestoneBuilder.builder().id(5L).build())
                .assignees(List.of(USER))
                .author(USER)
                .type(GitLabIssueDetailsType.INCIDENT)
                .assignee(USER)
                .userNotesCount(1)
                .mergeRequestsCount(2)
                .upvotes(3)
                .downvotes(4)
                .startDate(LocalDate.of(2026, 12, 1))
                .dueDate(LocalDate.of(2026, 12, 2))
                .confidential(true)
                .discussionLocked(false)
                .issueType("incident")
                .webUrl("https://example.test/i/2")
                .timeStats(GitLabIssuableTimeStatsBuilder.builder()
                        .timeEstimate(60)
                        .build())
                .taskCompletionStatus(
                        GitLabTaskCompletionStatusBuilder.builder().count(2).build())
                .weight(5)
                .blockingIssuesCount(6)
                .hasTasks(true)
                .taskStatus("1 of 2")
                .links(GitLabIssueDetailsLinksBuilder.builder()
                        .self("self")
                        .notes("notes")
                        .awardEmoji("emoji")
                        .project("project")
                        .closedAsDuplicateOf("duplicate")
                        .build())
                .references(
                        GitLabIssuableReferencesBuilder.builder().relative("#2").build())
                .severity(GitLabIssueDetailsSeverity.HIGH)
                .subscribed(true)
                .movedToId(9L)
                .imported(false)
                .importedFrom("none")
                .serviceDeskReplyTo("a@example.test")
                .epicIid(7L)
                .epic(GitLabEpicBaseEntityBuilder.builder().id(8L).build())
                .iteration(GitLabIterationBuilder.builder().id(10L).build())
                .healthStatus("on_track")
                .lockVersion(11)
                .build();

        final GitLabIssue result = IssueResponses.issue(details);

        assertSoftly(softly -> {
            softly.assertThat(result)
                    .hasNoNullFieldsOrProperties()
                    .hasFieldOrPropertyWithValue("iid", 2L)
                    .hasFieldOrPropertyWithValue("title", "Broken")
                    .hasFieldOrPropertyWithValue("state", GitLabIssueState.CLOSED)
                    .hasFieldOrPropertyWithValue("type", GitLabIssueType.INCIDENT)
                    .hasFieldOrPropertyWithValue("severity", GitLabIssueSeverity.HIGH)
                    .hasFieldOrPropertyWithValue("labels", List.of("bug"))
                    .hasFieldOrPropertyWithValue("healthStatus", "on_track");
            softly.assertThat(result.links().self()).isEqualTo("self");
            softly.assertThat(result.links().closedAsDuplicateOf()).isEqualTo("duplicate");
            softly.assertThat(result.milestone()).isSameAs(details.milestone());
        });
    }

    @Test
    void issue_shouldLeaveOptionalValuesNull_whenDetailsAreEmpty() {
        final GitLabIssueDetails details = GitLabIssueDetailsBuilder.builder().build();

        final GitLabIssue result = IssueResponses.issue(details);

        assertSoftly(softly -> {
            softly.assertThat(result.state()).isNull();
            softly.assertThat(result.type()).isNull();
            softly.assertThat(result.severity()).isNull();
            softly.assertThat(result.links()).isNull();
        });
    }

    @Test
    void issue_shouldThrowNullPointerException_whenDetailsAreNull() {
        final Throwable thrown = catchThrowable(() -> IssueResponses.issue(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void note_shouldCopyEveryValue_whenCreatedNoteIsFilled() {
        final GitLabIssueNoteWithCommandSummary created = GitLabIssueNoteWithCommandSummaryBuilder.builder()
                .id(1L)
                .type("DiscussionNote")
                .body("Thanks")
                .author(USER)
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .system(false)
                .noteableId(2L)
                .noteableType("Issue")
                .projectId(3L)
                .commitId("abc")
                .position(Map.of("k", "v"))
                .resolvable(true)
                .resolved(false)
                .resolvedBy(USER)
                .resolvedAt(MOMENT)
                .suggestions(List.of())
                .confidential(false)
                .internal(false)
                .imported(false)
                .importedFrom("none")
                .noteableIid(4L)
                .commandsChanges(Map.of("label", "bug"))
                .summary(List.of("Labeled"))
                .build();

        final GitLabNote result = IssueResponses.note(created);

        assertSoftly(softly -> {
            softly.assertThat(result).hasNoNullFieldsOrProperties();
            softly.assertThat(result.id()).isEqualTo(1L);
            softly.assertThat(result.body()).isEqualTo("Thanks");
            softly.assertThat(result.commandsChanges()).isEqualTo(Map.of("label", "bug"));
            softly.assertThat(result.noteableIid()).isEqualTo(4L);
        });
    }

    @Test
    void note_shouldThrowNullPointerException_whenCreatedNoteIsNull() {
        final Throwable thrown = catchThrowable(() -> IssueResponses.note(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
