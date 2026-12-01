package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsUpdateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectProjectSnippetsCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectProjectSnippetsUpdateVisibility;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class SnippetVisibilityTest {

    @Test
    void of_shouldMapWireValues_whenDocumented() {
        assertThat(SnippetVisibility.of("private")).isEqualTo(SnippetVisibility.PRIVATE);
        assertThat(SnippetVisibility.of("internal")).isEqualTo(SnippetVisibility.INTERNAL);
        assertThat(SnippetVisibility.of("public")).isEqualTo(SnippetVisibility.PUBLIC);
    }

    @Test
    void visibility_shouldThrowIllegalArgumentException_whenUnknown() {
        assertThatThrownBy(() -> SnippetVisibility.of("secret"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("secret");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> SnippetVisibility.of(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void of_shouldMapEveryCoreVisibility_whenLoopingFourCoreEnums() {
        final List<String> wireValues = new ArrayList<>();
        for (final GitLabProjectProjectSnippetsCreateVisibility each :
                GitLabProjectProjectSnippetsCreateVisibility.values()) {
            wireValues.add(each.value());
        }
        for (final GitLabProjectProjectSnippetsUpdateVisibility each :
                GitLabProjectProjectSnippetsUpdateVisibility.values()) {
            wireValues.add(each.value());
        }
        for (final GitLabCodeSnippetsCreateVisibility each : GitLabCodeSnippetsCreateVisibility.values()) {
            wireValues.add(each.value());
        }
        for (final GitLabCodeSnippetsUpdateVisibility each : GitLabCodeSnippetsUpdateVisibility.values()) {
            wireValues.add(each.value());
        }

        for (final String wireValue : wireValues) {
            assertThat(SnippetVisibility.of(wireValue).value()).isEqualTo(wireValue);
        }
        assertThat(wireValues).hasSize(4 * SnippetVisibility.values().length);
    }

    @Test
    void value_shouldMatchEveryCoreEnum_whenEveryVisibilityIsMapped() {
        for (final SnippetVisibility visibility : SnippetVisibility.values()) {
            final String value = visibility.value();
            assertThat(GitLabProjectProjectSnippetsCreateVisibility.of(value).name())
                    .isEqualTo(visibility.name());
            assertThat(GitLabProjectProjectSnippetsUpdateVisibility.of(value).name())
                    .isEqualTo(visibility.name());
            assertThat(GitLabCodeSnippetsCreateVisibility.of(value).name()).isEqualTo(visibility.name());
            assertThat(GitLabCodeSnippetsUpdateVisibility.of(value).name()).isEqualTo(visibility.name());
        }
    }
}
