package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.ProjectsFixtures.loadedProject;
import static io.github.piotr_janczukowicz.gitlab.sdk.ProjectsFixtures.profile;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabInstanceProjectsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabInstanceProjectsListFilterBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectWithAccessBuilder;
import io.github.piotr_janczukowicz.gitlab.api.users.GitLabUserAssociationsCount;
import io.github.piotr_janczukowicz.gitlab.api.users.GitLabUserProfile;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class UserTest {

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    @Test
    void user_shouldReturnLoadedUser_whenGitLabHasIt() throws IOException {
        final GitLabUserProfile response = profile(5L, "tanuki");
        when(gitLab.users().get(5L)).thenReturn(Optional.of(response));

        final Optional<User> user = sdk.user(5L);

        assertSoftly(softly -> {
            softly.assertThat(user).isPresent();
            softly.assertThat(user.orElseThrow().id()).isEqualTo(5L);
            softly.assertThat(user.orElseThrow().username()).isEqualTo("tanuki");
            softly.assertThat(user.orElseThrow().response()).isSameAs(response);
        });
    }

    @Test
    void user_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.users().get(5L)).thenReturn(Optional.empty());

        assertThat(sdk.user(5L)).isEmpty();
    }

    @Test
    void refresh_shouldReturnNewUser_whenGitLabHasIt() throws IOException {
        final GitLabUserProfile before = profile(5L, "tanuki");
        final GitLabUserProfile after = profile(5L, "renamed");
        when(gitLab.users().get(5L)).thenReturn(Optional.of(before), Optional.of(after));
        final User loaded = sdk.user(5L).orElseThrow();

        final User refreshed = loaded.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed).isNotSameAs(loaded);
            softly.assertThat(refreshed.username()).isEqualTo("renamed");
            softly.assertThat(loaded.username()).isEqualTo("tanuki");
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.users().get(5L)).thenReturn(Optional.of(profile(5L, "tanuki")), Optional.empty());
        final User loaded = sdk.user(5L).orElseThrow();

        final Throwable thrown = catchThrowable(loaded::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("is gone");
    }

    @Test
    void associationsCount_shouldReturnCounts_whenGitLabHasTheUser() throws IOException {
        final GitLabUserAssociationsCount counts = new GitLabUserAssociationsCount(1, 2, 3, 4);
        when(gitLab.users().getAssociationsCount(5L)).thenReturn(Optional.of(counts));
        final User user = new User(sdk, profile(5L, "tanuki"));

        final Optional<GitLabUserAssociationsCount> result = user.associationsCount();

        assertThat(result).containsSame(counts);
    }

    @Test
    void associationsCount_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.users().getAssociationsCount(5L)).thenReturn(Optional.empty());
        final User user = new User(sdk, profile(5L, "tanuki"));

        assertThat(user.associationsCount()).isEmpty();
        verify(gitLab.users()).getAssociationsCount(5L);
    }

    @Test
    void projects_shouldListByUserIdAndLoadEach_whenListed() throws IOException {
        final GitLabInstanceProjectsListFilter filter =
                GitLabInstanceProjectsListFilterBuilder.builder().owned(true).build();
        when(gitLab.projects().instance().list("7", filter).stream())
                .thenReturn(Stream.of(
                        GitLabProjectWithAccessBuilder.builder().id(3L).build()));
        when(gitLab.projects().project().get("3")).thenReturn(Optional.of(loadedProject(3L, "three")));
        final User user = new User(sdk, profile(7L, "tanuki"));

        final List<Project> projects = user.projects(filter).toList();

        assertThat(projects).extracting(Project::id).containsExactly("3");
    }

    @Test
    void projects_shouldThrowNullPointerException_whenFilterIsNull() {
        final User user = new User(sdk, profile(7L, "tanuki"));

        final Throwable thrown = catchThrowable(() -> user.projects(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void starredProjects_shouldListByUserIdAndLoadEach_whenListed() throws IOException {
        when(gitLab.projects().instance().listUsersStarredProjects("7").stream())
                .thenReturn(Stream.of(
                        GitLabProjectWithAccessBuilder.builder().id(4L).build()));
        when(gitLab.projects().project().get("4")).thenReturn(Optional.of(loadedProject(4L, "four")));
        final User user = new User(sdk, profile(7L, "tanuki"));

        final List<Project> projects = user.starredProjects().toList();

        assertThat(projects).extracting(Project::id).containsExactly("4");
    }

    @Test
    void constructor_shouldBePublicAndWrapTheResponse_whenCalled() throws ReflectiveOperationException {
        final GitLabUserProfile response = profile(5L, "tanuki");

        final User created = User.class
                .getConstructor(GitLabSdk.class, GitLabUserProfile.class)
                .newInstance(sdk, response);

        assertThat(created.response()).isSameAs(response);
    }
}
