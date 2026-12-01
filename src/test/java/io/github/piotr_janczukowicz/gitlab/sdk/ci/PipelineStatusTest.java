package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabProjectPipelinesListProjectStatus;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class PipelineStatusTest {

    @Test
    void value_shouldRoundTripThroughFrom_whenEveryConstant() {
        for (final PipelineStatus each : PipelineStatus.values()) {
            assertThat(PipelineStatus.of(each.value())).isEqualTo(each);
        }
        assertThat(PipelineStatus.of("waiting_for_resource").value()).isEqualTo("waiting_for_resource");
    }

    @Test
    void of_shouldMapEveryCoreValue_whenLoopingCoreEnums() {
        final List<String> wireValues = new ArrayList<>();
        for (final GitLabProjectPipelinesListProjectStatus each : GitLabProjectPipelinesListProjectStatus.values()) {
            if (!"all".equals(each.value())) {
                wireValues.add(each.value());
            }
        }

        for (final String wireValue : wireValues) {
            assertThat(PipelineStatus.of(wireValue).value()).isEqualTo(wireValue);
        }
        assertThat(wireValues).hasSize(1 * PipelineStatus.values().length);
    }

    @Test
    void value_shouldBeKnownToEveryCoreEnum_whenEveryConstantIsMapped() {
        for (final PipelineStatus each : PipelineStatus.values()) {
            final String value = each.value();
            assertThat(GitLabProjectPipelinesListProjectStatus.of(value).value())
                    .isEqualTo(value);
        }
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> PipelineStatus.of("unknown-value"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unknown-value");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> PipelineStatus.of(null)).isInstanceOf(NullPointerException.class);
    }
}
