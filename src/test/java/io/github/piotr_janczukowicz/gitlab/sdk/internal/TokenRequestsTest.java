package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabAccessTokenScope;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class TokenRequestsTest {

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<TokenRequests> constructor = TokenRequests.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void requireScopes_shouldReturnAnImmutableCopy_whenScopesAreGiven() {
        final List<GitLabAccessTokenScope> source = new ArrayList<>(Arrays.asList(GitLabAccessTokenScope.API));

        final List<GitLabAccessTokenScope> result = TokenRequests.requireScopes(source);
        source.add(GitLabAccessTokenScope.READ_API);

        assertSoftly(softly -> {
            softly.assertThat(result).containsExactly(GitLabAccessTokenScope.API);
            softly.assertThat(catchThrowable(() -> result.add(GitLabAccessTokenScope.READ_API)))
                    .isInstanceOf(UnsupportedOperationException.class);
        });
    }

    @Test
    void requireScopes_shouldThrowIllegalArgumentException_whenNoScopeIsGiven() {
        final Throwable thrown = catchThrowable(() -> TokenRequests.requireScopes(List.of()));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requireScopes_shouldThrowNullPointerException_whenScopesOrAScopeIsNull() {
        final Throwable nullScopes = catchThrowable(() -> TokenRequests.requireScopes(null));
        final Throwable nullScope =
                catchThrowable(() -> TokenRequests.requireScopes(Arrays.asList((GitLabAccessTokenScope) null)));

        assertSoftly(softly -> {
            softly.assertThat(nullScopes).isInstanceOf(NullPointerException.class);
            softly.assertThat(nullScope).isInstanceOf(NullPointerException.class);
        });
    }
}
