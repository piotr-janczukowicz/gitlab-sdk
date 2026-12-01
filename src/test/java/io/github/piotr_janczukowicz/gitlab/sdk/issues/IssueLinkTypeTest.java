package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.issuelinks.GitLabProjectIssueLinksCreateLinkType;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class IssueLinkTypeTest {

    @Test
    void value_shouldRoundTripThroughFrom_whenEveryConstant() {
        for (final IssueLinkType each : IssueLinkType.values()) {
            assertThat(IssueLinkType.of(each.value())).isEqualTo(each);
        }
        assertThat(IssueLinkType.IS_BLOCKED_BY.value()).isEqualTo("is_blocked_by");
    }

    @Test
    void of_shouldMapEveryCoreValue_whenLoopingCoreEnum() {
        for (final GitLabProjectIssueLinksCreateLinkType each : GitLabProjectIssueLinksCreateLinkType.values()) {
            assertThat(IssueLinkType.of(each.value()).value()).isEqualTo(each.value());
        }
        assertThat(GitLabProjectIssueLinksCreateLinkType.values()).hasSize(IssueLinkType.values().length);
    }

    @Test
    void value_shouldBeKnownToTheCoreEnum_whenEveryConstantIsMapped() {
        for (final IssueLinkType each : IssueLinkType.values()) {
            assertThat(GitLabProjectIssueLinksCreateLinkType.of(each.value()).value())
                    .isEqualTo(each.value());
        }
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> IssueLinkType.of("unknown-value"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unknown-value");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> IssueLinkType.of(null)).isInstanceOf(NullPointerException.class);
    }
}
