package io.github.piotr_janczukowicz.gitlab.sdk.wikis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.piotr_janczukowicz.gitlab.api.groupwikis.GitLabGroupWikisCreateFormat;
import io.github.piotr_janczukowicz.gitlab.api.groupwikis.GitLabGroupWikisUpdateFormat;
import io.github.piotr_janczukowicz.gitlab.api.projectwikis.GitLabProjectWikisCreateFormat;
import io.github.piotr_janczukowicz.gitlab.api.projectwikis.GitLabProjectWikisUpdateFormat;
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
                        GitLabProjectWikisCreateFormat.values(),
                        GitLabProjectWikisUpdateFormat.values(),
                        GitLabGroupWikisCreateFormat.values(),
                        GitLabGroupWikisUpdateFormat.values())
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
            assertThat(GitLabProjectWikisCreateFormat.of(format.value()).name()).isEqualTo(format.name());
            assertThat(GitLabProjectWikisUpdateFormat.of(format.value()).name()).isEqualTo(format.name());
            assertThat(GitLabGroupWikisCreateFormat.of(format.value()).name()).isEqualTo(format.name());
            assertThat(GitLabGroupWikisUpdateFormat.of(format.value()).name()).isEqualTo(format.name());
        }
    }

    private static String wireValue(final Enum<?> constant) {
        return switch (constant) {
            case GitLabProjectWikisCreateFormat each -> each.value();
            case GitLabProjectWikisUpdateFormat each -> each.value();
            case GitLabGroupWikisCreateFormat each -> each.value();
            case GitLabGroupWikisUpdateFormat each -> each.value();
            default -> throw new IllegalArgumentException("Not a wiki format: " + constant);
        };
    }
}
