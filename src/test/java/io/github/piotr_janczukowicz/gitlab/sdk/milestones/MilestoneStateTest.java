package io.github.piotr_janczukowicz.gitlab.sdk.milestones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.groupmilestones.GitLabGroupGroupMilestonesListState;
import io.github.piotr_janczukowicz.gitlab.api.projectmilestones.GitLabProjectProjectMilestonesListState;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class MilestoneStateTest {

    @Test
    void of_shouldMapWireValues_whenActiveOrClosed() {
        assertThat(MilestoneState.of("active")).isEqualTo(MilestoneState.ACTIVE);
        assertThat(MilestoneState.of("closed")).isEqualTo(MilestoneState.CLOSED);
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> MilestoneState.of("opened"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("opened");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> MilestoneState.of(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void value_shouldRoundTripThroughFrom_whenEveryConstant() {
        for (final MilestoneState each : MilestoneState.values()) {
            assertThat(MilestoneState.of(each.value())).isEqualTo(each);
        }
        assertThat(MilestoneState.of("active").value()).isEqualTo("active");
    }

    @Test
    void of_shouldMapEveryCoreValue_whenLoopingCoreEnums() {
        final List<String> wireValues = new ArrayList<>();
        for (final GitLabProjectProjectMilestonesListState each : GitLabProjectProjectMilestonesListState.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }
        for (final GitLabGroupGroupMilestonesListState each : GitLabGroupGroupMilestonesListState.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }

        for (final String wireValue : wireValues) {
            assertThat(MilestoneState.of(wireValue).value()).isEqualTo(wireValue);
        }
        assertThat(wireValues).hasSize(2 * MilestoneState.values().length);
    }

    @Test
    void value_shouldBeKnownToEveryCoreEnum_whenEveryConstantIsMapped() {
        for (final MilestoneState each : MilestoneState.values()) {
            final String value = each.value();
            assertThat(GitLabProjectProjectMilestonesListState.of(value).value())
                    .isEqualTo(value);
            assertThat(GitLabGroupGroupMilestonesListState.of(value).value()).isEqualTo(value);
        }
    }
}
