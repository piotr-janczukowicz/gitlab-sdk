package io.github.piotr_janczukowicz.gitlab.sdk.environments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.environments.GitLabProjectEnvironmentsCreateTier;
import io.github.piotr_janczukowicz.gitlab.api.environments.GitLabProjectEnvironmentsUpdateTier;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@UnitTest
class EnvironmentTierTest {

    @Test
    void of_shouldMapWireValues_whenDocumented() {
        assertThat(EnvironmentTier.of("production")).isEqualTo(EnvironmentTier.PRODUCTION);
        assertThat(EnvironmentTier.of("staging")).isEqualTo(EnvironmentTier.STAGING);
        assertThat(EnvironmentTier.of("testing")).isEqualTo(EnvironmentTier.TESTING);
        assertThat(EnvironmentTier.of("development")).isEqualTo(EnvironmentTier.DEVELOPMENT);
        assertThat(EnvironmentTier.of("other")).isEqualTo(EnvironmentTier.OTHER);
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> EnvironmentTier.of("qa"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("qa");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> EnvironmentTier.of(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void value_shouldMatchCoreWireValue_whenEveryTierIsMapped() {
        for (final EnvironmentTier tier : EnvironmentTier.values()) {
            assertThat(GitLabProjectEnvironmentsCreateTier.valueOf(tier.name()).value())
                    .isEqualTo(tier.value());
            assertThat(GitLabProjectEnvironmentsUpdateTier.valueOf(tier.name()).value())
                    .isEqualTo(tier.value());
        }
    }

    @Test
    void values_shouldCoverEveryCoreTier_whenCoreEnumsAreChecked() {
        final String[] names =
                Arrays.stream(EnvironmentTier.values()).map(Enum::name).toArray(String[]::new);

        assertThat(Arrays.stream(GitLabProjectEnvironmentsCreateTier.values()).map(Enum::name))
                .containsExactlyInAnyOrder(names);
        assertThat(Arrays.stream(GitLabProjectEnvironmentsUpdateTier.values()).map(Enum::name))
                .containsExactlyInAnyOrder(names);
    }
}
