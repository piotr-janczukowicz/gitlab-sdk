package io.github.piotr_janczukowicz.gitlab.sdk.runners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerType;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerWithUuidRunnerType;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiRunnerDetailsRunnerType;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@UnitTest
class RunnerTypeTest {

    @Test
    void of_shouldMapWireValues_whenDocumented() {
        assertThat(RunnerType.of("instance_type")).isEqualTo(RunnerType.INSTANCE_TYPE);
        assertThat(RunnerType.of("group_type")).isEqualTo(RunnerType.GROUP_TYPE);
        assertThat(RunnerType.of("project_type")).isEqualTo(RunnerType.PROJECT_TYPE);
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> RunnerType.of("unrecognized"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unrecognized");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> RunnerType.of(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void value_shouldMatchCoreWireValue_whenEveryTypeIsMapped() {
        for (final RunnerType type : RunnerType.values()) {
            assertThat(GitLabCiRunnerDetailsRunnerType.valueOf(type.name()).value())
                    .isEqualTo(type.value());
            assertThat(GitLabCiRunnerWithUuidRunnerType.valueOf(type.name()).value())
                    .isEqualTo(type.value());
            assertThat(GitLabCiRunnerType.valueOf(type.name()).value()).isEqualTo(type.value());
        }
    }

    @Test
    void values_shouldMatchCoreEnumsWithoutUnrecognized_whenCompared() {
        final String[] names =
                Arrays.stream(RunnerType.values()).map(Enum::name).toArray(String[]::new);

        assertThat(Arrays.stream(GitLabCiRunnerDetailsRunnerType.values())
                        .map(Enum::name)
                        .filter(name -> !"UNRECOGNIZED".equals(name)))
                .containsExactlyInAnyOrder(names);
        assertThat(Arrays.stream(GitLabCiRunnerWithUuidRunnerType.values())
                        .map(Enum::name)
                        .filter(name -> !"UNRECOGNIZED".equals(name)))
                .containsExactlyInAnyOrder(names);
    }
}
