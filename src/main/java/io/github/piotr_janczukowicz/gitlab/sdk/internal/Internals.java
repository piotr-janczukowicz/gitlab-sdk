package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.ci.Job;
import io.github.piotr_janczukowicz.gitlab.sdk.code.Commit;
import io.github.piotr_janczukowicz.gitlab.sdk.code.CommitDraft;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Label;
import io.github.piotr_janczukowicz.gitlab.sdk.members.GroupMember;
import io.github.piotr_janczukowicz.gitlab.sdk.members.Member;
import java.lang.invoke.MethodHandles;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * Gives the object packages of the SDK access to the wrapped {@link GitLab} client, and to the SDK that made an object,
 * lets {@link Project} create its commit drafts and the object packages create user handles, without exposing any of it
 * in the public API. This package is not exported by the module, so applications cannot name it. {@link GitLabSdk},
 * {@link Project}, {@link Group}, {@link Member} and {@link GroupMember} each register their access when their class is
 * initialized, which always happens before an instance exists. {@link CommitDraft} registers its factory the same way,
 * and {@link #newCommitDraft(Project, String, String)} initializes that class first, because no instance exists yet
 * when the factory is needed; {@link User}, {@link Commit}, {@link Job} and {@link Label} register their handle
 * factories in the same way. Only the first registration of each access or factory counts, so code that registers later
 * cannot redirect the objects. A handle to another project or group of the same SDK is made through {@code
 * sdk(owner).project(id)} or {@code sdk(owner).group(id)}. The package is hidden only when the module runs on the
 * module path; on the classpath the accessors are public, so the encapsulation is a convention and not a security
 * boundary, and code in the same JVM is trusted.
 */
public final class Internals {

    private static final AtomicReference<@Nullable Function<Project, GitLabSdk>> PROJECT_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<Group, GitLabSdk>> GROUP_ACCESS = new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<GitLabSdk, GitLab>> SDK_ACCESS = new AtomicReference<>();
    private static final AtomicReference<@Nullable UnaryOperator<Member>> ALL_MEMBERS_ACCESS = new AtomicReference<>();
    private static final AtomicReference<@Nullable UnaryOperator<GroupMember>> ALL_GROUP_MEMBERS_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable CommitDraftFactory> COMMIT_DRAFTS = new AtomicReference<>();
    private static final AtomicReference<@Nullable UserFactory> USERS = new AtomicReference<>();
    private static final AtomicReference<@Nullable CommitFactory> COMMITS = new AtomicReference<>();
    private static final AtomicReference<@Nullable JobFactory> JOBS = new AtomicReference<>();
    private static final AtomicReference<@Nullable LabelFactory> LABELS = new AtomicReference<>();

    private Internals() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Registers how to reach the SDK of a project. Called by {@link Project} when it is initialized. Only the first
     * registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK a project was made by
     */
    public static void registerProjectAccess(final Function<Project, GitLabSdk> access) {
        PROJECT_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the SDK of a group. Called by {@link Group} when it is initialized. Only the first
     * registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK a group was made by
     */
    public static void registerGroupAccess(final Function<Group, GitLabSdk> access) {
        GROUP_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the client of an SDK. Called by {@link GitLabSdk} when it is initialized. Only the first
     * registration counts, so code that calls this later cannot redirect the objects to another client.
     *
     * @param access the function that returns the client of an SDK
     */
    public static void registerSdkAccess(final Function<GitLabSdk, GitLab> access) {
        SDK_ACCESS.compareAndSet(null, access);
    }

    /**
     * Returns the SDK a project was made by, for example to make a handle to the fork a pipeline ran in with
     * {@code sdk(project).project(id)}. No request is made.
     *
     * @param project the project
     * @return the SDK of the project
     * @throws NullPointerException if the project access was never registered
     */
    public static GitLabSdk sdk(final Project project) {
        return requireNonNull(PROJECT_ACCESS.get(), "projectAccess").apply(project);
    }

    /**
     * Returns the SDK a group was made by, for example to make a handle to the project an item of a group milestone
     * belongs to with {@code sdk(group).project(id)}. No request is made.
     *
     * @param group the group
     * @return the SDK of the group
     * @throws NullPointerException if the group access was never registered
     */
    public static GitLabSdk sdk(final Group group) {
        return requireNonNull(GROUP_ACCESS.get(), "groupAccess").apply(group);
    }

    /**
     * Returns the client behind an SDK.
     *
     * @param sdk the SDK
     * @return the wrapped client
     * @throws NullPointerException if the SDK access was never registered
     */
    public static GitLab gitlab(final GitLabSdk sdk) {
        return requireNonNull(SDK_ACCESS.get(), "sdkAccess").apply(sdk);
    }

    /**
     * Returns the client behind a project: the client of its SDK.
     *
     * @param project the project
     * @return the wrapped client
     * @throws NullPointerException if the project or SDK access was never registered
     */
    public static GitLab gitlab(final Project project) {
        return gitlab(sdk(project));
    }

    /**
     * Returns the client behind a group: the client of its SDK.
     *
     * @param group the group
     * @return the wrapped client
     * @throws NullPointerException if the group or SDK access was never registered
     */
    public static GitLab gitlab(final Group group) {
        return gitlab(sdk(group));
    }

    /**
     * Registers how to mark a project member as listed by {@code GET /projects/{id}/members/all}. Called by
     * {@link Member} when it is initialized. Only the first registration counts.
     *
     * @param access the function that returns a copy of a member marked as listed with the inherited members
     */
    public static void registerInheritedMemberMarker(final UnaryOperator<Member> access) {
        ALL_MEMBERS_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to mark a group member as listed by {@code GET /groups/{id}/members/all}. Called by
     * {@link GroupMember} when it is initialized. Only the first registration counts.
     *
     * @param access the function that returns a copy of a member marked as listed with the inherited members
     */
    public static void registerInheritedGroupMemberMarker(final UnaryOperator<GroupMember> access) {
        ALL_GROUP_MEMBERS_ACCESS.compareAndSet(null, access);
    }

    /**
     * Returns a copy of a project member marked as listed with the inherited members, so that its {@code refresh()}
     * loads it through {@code GET /projects/{id}/members/all/{user_id}}. No request is made. Pass a member built with
     * its public constructor, which initializes {@link Member} and so registers the access.
     *
     * @param member the member as listed
     * @return the marked copy
     * @throws NullPointerException if the access was never registered
     */
    public static Member markInherited(final Member member) {
        return requireNonNull(ALL_MEMBERS_ACCESS.get(), "allMembersAccess").apply(member);
    }

    /**
     * Returns a copy of a group member marked as listed with the inherited members, so that its {@code refresh()} loads
     * it through {@code GET /groups/{id}/members/all/{user_id}}. No request is made. Pass a member built with its
     * public constructor, which initializes {@link GroupMember} and so registers the access.
     *
     * @param member the member as listed
     * @return the marked copy
     * @throws NullPointerException if the access was never registered
     */
    public static GroupMember markInherited(final GroupMember member) {
        return requireNonNull(ALL_GROUP_MEMBERS_ACCESS.get(), "allGroupMembersAccess")
                .apply(member);
    }

    /**
     * Registers how to create a commit draft. Called by {@link CommitDraft} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the factory of commit drafts
     */
    public static void registerCommitDraftFactory(final CommitDraftFactory factory) {
        COMMIT_DRAFTS.compareAndSet(null, factory);
    }

    /**
     * Creates a commit draft for a branch of a project. No request is made.
     *
     * @param project the project to commit to
     * @param branch the branch to commit to
     * @param message the commit message
     * @return the draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static CommitDraft newCommitDraft(final Project project, final String branch, final String message) {
        initialize(CommitDraft.class);
        return requireNonNull(COMMIT_DRAFTS.get(), "commitDraftFactory").create(project, branch, message);
    }

    /**
     * Registers how to create a user handle. Called by {@link User} when it is initialized. Only the first registration
     * counts.
     *
     * @param factory the factory of user handles
     */
    public static void registerUserFactory(final UserFactory factory) {
        USERS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a user: it holds the id and the username only, and loads nothing until one of its methods
     * asks GitLab. No request is made.
     *
     * @param sdk the SDK that makes the calls
     * @param id the numeric id of the user
     * @param username the username
     * @return the handle
     * @throws NullPointerException if {@code sdk} or {@code username} is {@code null}
     * @throws IllegalArgumentException if {@code username} is blank
     */
    public static User userHandle(final GitLabSdk sdk, final long id, final String username) {
        initialize(User.class);
        return requireNonNull(USERS.get(), "userFactory").create(sdk, id, username);
    }

    /**
     * Registers how to create a commit handle. Called by {@link Commit} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the factory of commit handles
     */
    public static void registerCommitFactory(final CommitFactory factory) {
        COMMITS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a commit from the summary GitLab lists it with: it holds the summary's SHA, title, message
     * and creation time, and loads the rest only through {@code find()}. No request is made.
     *
     * @param project the project the commit belongs to
     * @param summary the summary
     * @return the handle
     * @throws NullPointerException if an argument is {@code null} or the summary has no SHA
     * @throws IllegalArgumentException if the SHA is blank
     */
    public static Commit commitHandle(final Project project, final GitLabCommit summary) {
        initialize(Commit.class);
        return requireNonNull(COMMITS.get(), "commitFactory").create(project, summary);
    }

    /**
     * Registers how to create a job handle. Called by {@link Job} when it is initialized. Only the first registration
     * counts.
     *
     * @param factory the factory of job handles
     */
    public static void registerJobFactory(final JobFactory factory) {
        JOBS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a job from the summary GitLab lists it with: it holds the summary's id, name, status, stage,
     * pipeline and creation time, and loads the rest only through {@code find()}. No request is made.
     *
     * @param project the project the job belongs to
     * @param summary the summary
     * @return the handle
     * @throws NullPointerException if an argument is {@code null} or the summary has no id
     */
    public static Job jobHandle(final Project project, final GitLabCiJobBasicWithProject summary) {
        initialize(Job.class);
        return requireNonNull(JOBS.get(), "jobFactory").create(project, summary);
    }

    /**
     * Registers how to create a label handle. Called by {@link Label} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the factory of label handles
     */
    public static void registerLabelFactory(final LabelFactory factory) {
        LABELS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a label: it holds the project and the name only, and loads nothing until one of its methods
     * asks GitLab. No request is made.
     *
     * @param project the project the label belongs to
     * @param name the name of the label
     * @return the handle
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public static Label labelHandle(final Project project, final String name) {
        initialize(Label.class);
        return requireNonNull(LABELS.get(), "labelFactory").create(project, name);
    }

    static void initialize(final Class<?> type) {
        try {
            MethodHandles.lookup().ensureInitialized(type);
        } catch (final IllegalAccessException e) {
            throw new IllegalStateException("Cannot initialize " + type.getName(), e);
        }
    }

    /** Creates a {@link CommitDraft}. */
    @FunctionalInterface
    public interface CommitDraftFactory {

        /**
         * Creates a commit draft.
         *
         * @param project the project the draft commits to
         * @param branch the branch to commit to
         * @param message the commit message
         * @return the draft
         */
        CommitDraft create(Project project, String branch, String message);
    }

    /** Creates a {@link User} handle. */
    @FunctionalInterface
    public interface UserFactory {

        /**
         * Creates a user handle.
         *
         * @param sdk the SDK that makes the calls
         * @param id the numeric id of the user
         * @param username the username
         * @return the handle
         */
        User create(GitLabSdk sdk, long id, String username);
    }

    /** Creates a {@link Commit} handle. */
    @FunctionalInterface
    public interface CommitFactory {

        /**
         * Creates a commit handle.
         *
         * @param project the project the commit belongs to
         * @param summary the summary GitLab lists the commit with
         * @return the handle
         */
        Commit create(Project project, GitLabCommit summary);
    }

    /** Creates a {@link Job} handle. */
    @FunctionalInterface
    public interface JobFactory {

        /**
         * Creates a job handle.
         *
         * @param project the project the job belongs to
         * @param summary the summary GitLab lists the job with
         * @return the handle
         */
        Job create(Project project, GitLabCiJobBasicWithProject summary);
    }

    /** Creates a {@link Label} handle. */
    @FunctionalInterface
    public interface LabelFactory {

        /**
         * Creates a label handle.
         *
         * @param project the project the label belongs to
         * @param name the name of the label
         * @return the handle
         */
        Label create(Project project, String name);
    }
}
