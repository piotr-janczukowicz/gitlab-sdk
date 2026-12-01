package io.github.piotr_janczukowicz.gitlab.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupListVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectforks.GitLabProjectForksCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectListVisibility;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class VisibilityTest {

    @Test
    void value_shouldRoundTripThroughFrom_whenEveryConstant() {
        for (final Visibility each : Visibility.values()) {
            assertThat(Visibility.of(each.value())).isEqualTo(each);
        }
        assertThat(Visibility.of("private").value()).isEqualTo("private");
    }

    @Test
    void of_shouldMapEveryCoreValue_whenLoopingCoreEnums() {
        final List<String> wireValues = new ArrayList<>();
        for (final GitLabProjectListVisibility each : GitLabProjectListVisibility.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }
        for (final GitLabGroupListVisibility each : GitLabGroupListVisibility.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }
        for (final GitLabProjectForksCreateVisibility each : GitLabProjectForksCreateVisibility.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }

        for (final String wireValue : wireValues) {
            assertThat(Visibility.of(wireValue).value()).isEqualTo(wireValue);
        }
        assertThat(wireValues).hasSize(3 * Visibility.values().length);
    }

    @Test
    void value_shouldBeKnownToEveryCoreEnum_whenEveryConstantIsMapped() {
        for (final Visibility each : Visibility.values()) {
            final String value = each.value();
            assertThat(GitLabProjectListVisibility.of(value).value()).isEqualTo(value);
            assertThat(GitLabGroupListVisibility.of(value).value()).isEqualTo(value);
            assertThat(GitLabProjectForksCreateVisibility.of(value).value()).isEqualTo(value);
        }
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> Visibility.of("unknown-value"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unknown-value");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> Visibility.of(null)).isInstanceOf(NullPointerException.class);
    }
}
