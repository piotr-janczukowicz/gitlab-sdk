package io.github.piotr_janczukowicz.gitlab.sdk.protection;

import static io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectionFixtures.access;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedRefAccessLevel;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ProtectedAccessesTest {

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<ProtectedAccesses> constructor = ProtectedAccesses.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void accesses_shouldMapEveryEntry_whenLevelsAreKnown() {
        final List<GitLabProtectedRefAccessLevel> levels = ProtectedAccesses.accesses(List.of(
                access(GitLabProtectedRefAccessLevel.DEVELOPER), access(GitLabProtectedRefAccessLevel.ADMINISTRATOR)));

        assertThat(levels)
                .containsExactly(GitLabProtectedRefAccessLevel.DEVELOPER, GitLabProtectedRefAccessLevel.ADMINISTRATOR);
    }
}
