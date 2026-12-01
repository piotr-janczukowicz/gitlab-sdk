package io.github.piotr_janczukowicz.gitlab.sdk.wikis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.groupwikis.GitLabGroupGroupWikisCreateFormat;
import io.github.piotr_janczukowicz.gitlab.api.groupwikis.GitLabGroupGroupWikisUpdateFormat;
import io.github.piotr_janczukowicz.gitlab.api.projectwikis.GitLabProjectProjectWikisCreateFormat;
import io.github.piotr_janczukowicz.gitlab.api.projectwikis.GitLabProjectProjectWikisUpdateFormat;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class WikiFormatTest {

    @Test
    void of_shouldMapWireValues_whenDocumented() {
        assertThat(WikiFormat.of("markdown")).isEqualTo(WikiFormat.MARKDOWN);
        assertThat(WikiFormat.of("rdoc")).isEqualTo(WikiFormat.RDOC);
        assertThat(WikiFormat.of("asciidoc")).isEqualTo(WikiFormat.ASCIIDOC);
        assertThat(WikiFormat.of("org")).isEqualTo(WikiFormat.ORG);
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenValueIsUnknown() {
        assertThatThrownBy(() -> WikiFormat.of("textile"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("textile");
    }

    @Test
    void of_shouldThrowNullPointerException_whenValueIsNull() {
        assertThatThrownBy(() -> WikiFormat.of(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void of_shouldMapEveryCoreFormat_whenLoopingFourCoreEnums() {
        final List<String> wireValues = List.of(
                        GitLabProjectProjectWikisCreateFormat.values(),
                        GitLabProjectProjectWikisUpdateFormat.values(),
                        GitLabGroupGroupWikisCreateFormat.values(),
                        GitLabGroupGroupWikisUpdateFormat.values())
                .stream()
                .flatMap(Arrays::stream)
                .map(WikiFormatTest::wireValue)
                .toList();

        for (final String wireValue : wireValues) {
            assertThat(WikiFormat.of(wireValue).value()).isEqualTo(wireValue);
        }
        assertThat(wireValues).hasSize(4 * WikiFormat.values().length);
    }

    @Test
    void value_shouldMatchEveryCoreEnum_whenEveryFormatIsMapped() {
        for (final WikiFormat format : WikiFormat.values()) {
            assertThat(GitLabProjectProjectWikisCreateFormat.of(format.value()).name())
                    .isEqualTo(format.name());
            assertThat(GitLabProjectProjectWikisUpdateFormat.of(format.value()).name())
                    .isEqualTo(format.name());
            assertThat(GitLabGroupGroupWikisCreateFormat.of(format.value()).name())
                    .isEqualTo(format.name());
            assertThat(GitLabGroupGroupWikisUpdateFormat.of(format.value()).name())
                    .isEqualTo(format.name());
        }
    }

    private static String wireValue(final Enum<?> constant) {
        return switch (constant) {
            case GitLabProjectProjectWikisCreateFormat each -> each.value();
            case GitLabProjectProjectWikisUpdateFormat each -> each.value();
            case GitLabGroupGroupWikisCreateFormat each -> each.value();
            case GitLabGroupGroupWikisUpdateFormat each -> each.value();
            default -> throw new IllegalArgumentException("Not a wiki format: " + constant);
        };
    }
}
