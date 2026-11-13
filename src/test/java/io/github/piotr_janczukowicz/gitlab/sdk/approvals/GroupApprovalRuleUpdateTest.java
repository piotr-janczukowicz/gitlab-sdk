package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.fullGroupRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.groupRule;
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
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupApprovalRule;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupUpdateApprovalRulePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class GroupApprovalRuleUpdateTest {

    private static final String ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private GroupApprovalRule sut(final GitLabGroupApprovalRule response) {
        return new GroupApprovalRule(GitLabSdk.of(gitLab).group(ID), response);
    }

    private GitLabGroupUpdateApprovalRulePayload sentUpdate() throws IOException {
        final ArgumentCaptor<GitLabGroupUpdateApprovalRulePayload> payload =
                ArgumentCaptor.forClass(GitLabGroupUpdateApprovalRulePayload.class);
        verify(gitLab.groups()).updateApprovalRule(eq(ID), eq(3L), payload.capture());
        return payload.getValue();
    }

    private void stubUpdate() throws IOException {
        when(gitLab.groups().updateApprovalRule(eq(ID), eq(3L), any(GitLabGroupUpdateApprovalRulePayload.class)))
                .thenReturn(fullGroupRule(3L));
    }

    @Test
    void send_shouldSendOnlySetFields_whenNameAndCountAreSet() throws IOException {
        stubUpdate();

        final GroupApprovalRule result =
                sut(groupRule(3L)).update().name("sec").approvalsRequired(1).send();

        final GitLabGroupUpdateApprovalRulePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.name()).isEqualTo("sec");
            softly.assertThat(payload.approvalsRequired()).isEqualTo(1);
            softly.assertThat(payload.userIds()).isNull();
            softly.assertThat(payload.groupIds()).isNull();
            softly.assertThat(payload.ruleType()).isNull();
            softly.assertThat(result.id()).isEqualTo(3L);
        });
    }

    @Test
    void send_shouldSendApprovers_whenUsersAndGroupsAreSet() throws IOException {
        stubUpdate();

        sut(groupRule(3L)).update().userIds(List.of(1L, 2L)).groupIds(List.of()).send();

        final GitLabGroupUpdateApprovalRulePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.userIds()).containsExactly(1L, 2L);
            softly.assertThat(payload.groupIds()).isEmpty();
        });
    }

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final GroupApprovalRuleUpdate update = sut(groupRule(3L)).update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void setters_shouldThrowOnBadArguments_whenNullBlankOrNegative() {
        final GroupApprovalRuleUpdate update = sut(groupRule(3L)).update();

        final Throwable blank = catchThrowable(() -> update.name(" "));
        final Throwable negative = catchThrowable(() -> update.approvalsRequired(-1));
        final Throwable nullIds = catchThrowable(() -> update.groupIds(null));

        assertSoftly(softly -> {
            softly.assertThat(blank).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(negative).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(nullIds).isInstanceOf(NullPointerException.class);
        });
    }
}
