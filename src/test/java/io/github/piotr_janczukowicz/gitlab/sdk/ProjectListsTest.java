package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.ProjectsFixtures.loadedProject;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProjectTemplatesGetVariants;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabTemplate;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabTemplateBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabTemplateList;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabTemplateListBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.events.GitLabEvent;
import io.github.piotr_janczukowicz.gitlab.api.events.GitLabEventBuilder;
import io.github.piotr_janczukowicz.gitlab.api.events.GitLabProjectEventsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.events.GitLabProjectEventsListFilterBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectHousekeepingPayload;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectHousekeepingTask;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabPublicGroupDetails;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabPublicGroupDetailsBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projecttemplates.GitLabTemplateType;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class ProjectListsTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project sut = GitLabSdk.of(gitLab).project(ID);

    @Test
    void users_shouldReturnUserHandles_whenListed() throws IOException {
        final GitLabUserBasic user =
                GitLabUserBasicBuilder.builder().id(4L).username("tanuki").build();
        when(gitLab.projects().project().listUsers(ID).stream()).thenReturn(Stream.of(user));

        final List<User> users = sut.users().toList();

        assertThat(users).extracting(User::id, User::username).containsExactly(tuple(4L, "tanuki"));
    }

    @Test
    void users_shouldBeLazyAndSingleUse_whenNotConsumed() throws IOException {
        final AtomicInteger consumed = new AtomicInteger();
        when(gitLab.projects().project().listUsers(ID).stream())
                .thenReturn(Stream.of(4L, 5L).map(id -> {
                    consumed.incrementAndGet();
                    return GitLabUserBasicBuilder.builder()
                            .id(id)
                            .username("u" + id)
                            .build();
                }));

        final Stream<User> users = sut.users();
        final int beforeConsuming = consumed.get();
        final List<User> first = users.limit(1).toList();
        final Throwable thrown = catchThrowable(users::toList);

        assertSoftly(softly -> {
            softly.assertThat(beforeConsuming).isZero();
            softly.assertThat(first).hasSize(1);
            softly.assertThat(consumed).hasValue(1);
            softly.assertThat(thrown).isInstanceOf(IllegalStateException.class);
        });
    }

    @Test
    void ancestorGroups_shouldBeLazyAndSingleUse_whenNotConsumed() throws IOException {
        final AtomicInteger consumed = new AtomicInteger();
        when(gitLab.projects().project().listGroups(ID).stream())
                .thenReturn(Stream.of(1L, 2L).map(id -> {
                    consumed.incrementAndGet();
                    return GitLabPublicGroupDetailsBuilder.builder().id(id).build();
                }));

        final Stream<Group> groups = sut.ancestorGroups();
        final int beforeConsuming = consumed.get();
        final List<Group> first = groups.limit(1).toList();
        final Throwable thrown = catchThrowable(groups::toList);

        assertSoftly(softly -> {
            softly.assertThat(beforeConsuming).isZero();
            softly.assertThat(first).hasSize(1);
            softly.assertThat(consumed).hasValue(1);
            softly.assertThat(thrown).isInstanceOf(IllegalStateException.class);
        });
    }

    @Test
    void templates_shouldBeLazyAndSingleUse_whenNotConsumed() throws IOException {
        final AtomicInteger consumed = new AtomicInteger();
        when(gitLab.projectTemplates().list(ID, GitLabTemplateType.LICENSES).stream())
                .thenReturn(Stream.of("MIT", "Apache").map(key -> {
                    consumed.incrementAndGet();
                    return GitLabTemplateListBuilder.builder().key(key).build();
                }));

        final Stream<GitLabTemplateList> templates = sut.templates(GitLabTemplateType.LICENSES);
        final int beforeConsuming = consumed.get();
        final List<GitLabTemplateList> first = templates.limit(1).toList();
        final Throwable thrown = catchThrowable(templates::toList);

        assertSoftly(softly -> {
            softly.assertThat(beforeConsuming).isZero();
            softly.assertThat(first).hasSize(1);
            softly.assertThat(consumed).hasValue(1);
            softly.assertThat(thrown).isInstanceOf(IllegalStateException.class);
        });
    }

    @Test
    void ancestorGroups_shouldReturnGroupHandles_whenListed() throws IOException {
        final GitLabPublicGroupDetails group =
                GitLabPublicGroupDetailsBuilder.builder().id(9L).build();
        when(gitLab.projects().project().listGroups(ID).stream()).thenReturn(Stream.of(group));

        final List<Group> groups = sut.ancestorGroups().toList();

        assertThat(groups).extracting(Group::id).containsExactly("9");
    }

    @Test
    void events_shouldPassRecordsThrough_whenListed() throws IOException {
        final GitLabEvent event = GitLabEventBuilder.builder().id(8L).build();
        when(gitLab.events().project().list(ID).stream()).thenReturn(Stream.of(event));

        final List<GitLabEvent> events = sut.events().toList();

        assertThat(events).singleElement().isSameAs(event);
    }

    @Test
    void events_shouldPassFilterToCore_whenFilterIsGiven() throws IOException {
        final GitLabProjectEventsListFilter filter =
                GitLabProjectEventsListFilterBuilder.builder().action("pushed").build();
        final GitLabEvent event = GitLabEventBuilder.builder().id(8L).build();
        when(gitLab.events().project().list(ID, filter).stream()).thenReturn(Stream.of(event));

        final List<GitLabEvent> events = sut.events(filter).toList();

        assertThat(events).singleElement().isSameAs(event);
    }

    @Test
    void events_shouldThrowNullPointerException_whenFilterIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.events(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void events_shouldThrowIllegalStateException_whenStreamIsConsumedTwice() throws IOException {
        when(gitLab.events().project().list(ID).stream()).thenReturn(Stream.empty());
        final Stream<GitLabEvent> events = sut.events();
        events.toList();

        final Throwable thrown = catchThrowable(events::toList);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void star_shouldStarAndReturnReloadedProject_whenCalled() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(loadedProject(7L, "demo")));

        final Project starred = sut.star();

        verify(gitLab.projectStarring()).createStar(ID);
        assertThat(starred.response().path()).isEqualTo("demo");
    }

    @Test
    void star_shouldThrowIllegalStateException_whenGoneAfterStarring() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::star);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining(ID);
    }

    @Test
    void unstar_shouldUnstarAndReturnReloadedProject_whenCalled() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(loadedProject(7L, "demo")));

        final Project unstarred = sut.unstar();

        verify(gitLab.projectStarring()).createUnstar(ID);
        assertThat(unstarred.response().path()).isEqualTo("demo");
    }

    @Test
    void languages_shouldReturnUnmodifiableCopy_whenLoaded() throws IOException {
        final Map<String, Double> core = new LinkedHashMap<>();
        core.put("Java", 80.5);
        core.put("Shell", 19.5);
        when(gitLab.projects().project().getLanguages(ID)).thenReturn(core);

        final Map<String, Double> languages = sut.languages();
        core.put("Ruby", 1.0);
        final Throwable thrown = catchThrowable(() -> languages.put("Go", 2.0));

        assertSoftly(softly -> {
            softly.assertThat(languages).containsExactly(Map.entry("Java", 80.5), Map.entry("Shell", 19.5));
            softly.assertThat(thrown).isInstanceOf(UnsupportedOperationException.class);
        });
    }

    @Test
    void startHousekeeping_shouldSendNoTask_whenCalledWithoutOne() throws IOException {
        sut.startHousekeeping();

        final ArgumentCaptor<GitLabProjectHousekeepingPayload> payload =
                ArgumentCaptor.forClass(GitLabProjectHousekeepingPayload.class);
        verify(gitLab.projects().project()).housekeeping(eq(ID), payload.capture());
        assertThat(payload.getValue().task()).isNull();
    }

    @Test
    void startHousekeeping_shouldSendTask_whenTaskIsGiven() throws IOException {
        sut.startHousekeeping(GitLabProjectHousekeepingTask.PRUNE);

        final ArgumentCaptor<GitLabProjectHousekeepingPayload> payload =
                ArgumentCaptor.forClass(GitLabProjectHousekeepingPayload.class);
        verify(gitLab.projects().project()).housekeeping(eq(ID), payload.capture());
        assertThat(payload.getValue().task()).isEqualTo(GitLabProjectHousekeepingTask.PRUNE);
    }

    @Test
    void templates_shouldListWithMatchingCoreType_whenTypeIsGiven() throws IOException {
        final GitLabTemplateList template =
                GitLabTemplateListBuilder.builder().key("MIT").name("MIT").build();
        when(gitLab.projectTemplates().list(ID, GitLabTemplateType.LICENSES).stream())
                .thenReturn(Stream.of(template));

        final List<GitLabTemplateList> templates =
                sut.templates(GitLabTemplateType.LICENSES).toList();

        assertThat(templates).singleElement().isSameAs(template);
    }

    @Test
    void templates_shouldThrowNullPointerException_whenTypeIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.templates(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void template_shouldLoadWithMatchingCoreType_whenFound() throws IOException {
        final GitLabTemplate template =
                GitLabTemplateBuilder.builder().name("Java").content("*.class").build();
        when(gitLab.projectTemplates().get(ID, GitLabTemplateType.GITIGNORES, "Java"))
                .thenReturn(Optional.of(template));

        final Optional<GitLabProjectTemplatesGetVariants> found = sut.template(GitLabTemplateType.GITIGNORES, "Java");

        assertThat(found).containsSame(template);
    }

    @Test
    void template_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.projectTemplates().get(ID, GitLabTemplateType.ISSUES, "Bug"))
                .thenReturn(Optional.empty());

        assertThat(sut.template(GitLabTemplateType.ISSUES, "Bug")).isEmpty();
        verify(gitLab.projectTemplates()).get(ID, GitLabTemplateType.ISSUES, "Bug");
    }

    @Test
    void template_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.template(GitLabTemplateType.ISSUES, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void template_shouldThrowNullPointerException_whenTypeIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.template(null, "Bug"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
