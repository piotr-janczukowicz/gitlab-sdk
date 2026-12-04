# gitlab-sdk

Java 21 object layer over [gitlab-rest-client](https://github.com/piotr-janczukowicz/gitlab-rest-client): objects that
carry methods which call the GitLab REST API, such as `project.createIssue(...)` and `issue.close()`.

[![Maven Central](https://img.shields.io/maven-central/v/io.github.piotr-janczukowicz/gitlab-sdk)](https://central.sonatype.com/artifact/io.github.piotr-janczukowicz/gitlab-sdk)
![Java 21](https://img.shields.io/badge/Java-21-orange.svg)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Build](https://github.com/piotr-janczukowicz/gitlab-sdk/actions/workflows/main.yml/badge.svg)](https://github.com/piotr-janczukowicz/gitlab-sdk/actions/workflows/main.yml)

## Why this library

- **Objects instead of coordinates.** An issue knows its project, so `issue.comment("Thanks")` needs no project id and
  no issue number.
- **What GitLab holds, not a copy.** Every operation returns a new object built from GitLab's answer. Objects are
  immutable, and `refresh()` reloads one.
- **No hidden requests.** A `Project` from `sdk.project("my-group/my-project")` and a `Group` from
  `sdk.group("my-group")` are handles and make no request until you call `find()`; `Me` from `sdk.me()` is a handle
  too, loaded by `profile()`. Every other object is loaded, and every network call is a visible method call.
- **The client stays within reach.** Every object has `response()`, the complete `gitlab-rest-client` response, and you
  keep the `GitLab` client you passed in for everything the objects do not cover.
- **Small on purpose.** Synchronous REST only: no async API and no GraphQL.

## Install

**Requirements:** Java 21. The library is a Java module, `io.github.piotr_janczukowicz.gitlabsdk`, and also works on the
class path. It depends on `gitlab-rest-client`, which Maven brings in.

```xml
<dependency>
    <groupId>io.github.piotr-janczukowicz</groupId>
    <artifactId>gitlab-sdk</artifactId>
    <version>19.7.0</version>
</dependency>
```

The versions follow `gitlab-rest-client`: SDK `19.7.N` pairs with `gitlab-rest-client` `19.7.N`. The newest release is on the
[releases page](https://github.com/piotr-janczukowicz/gitlab-sdk/releases). The library is new and not yet proven in
production; see the [Disclaimer](#disclaimer).

## Quick start

`GitLabSdk` wraps a `GitLab` client from `gitlab-rest-client`, so authentication, the instance (gitlab.com, GitLab
Dedicated or self-managed), the tier and limits are configured on the client as usual. The SDK has no configuration of
its own.

```java
try (GitLabClient client = GitLabClients.create(
        GitLabAuthenticationProviders.personalToken(System.getenv("GITLAB_TOKEN")), "my-app/1.0")) {
    GitLabSdk sdk = GitLabSdk.of(client);

    Project project = sdk.project("my-group/my-project");
    Issue issue = project.createIssue("Found a bug");
    issue.comment("Looking into it");
    Issue closed = issue.close();                       // GitLab's answer, not a local copy

    project.issues().limit(10).forEach(listed -> System.out.println(listed.iid() + " " + listed.title()));
}
```

The `try` block only keeps the example short and closes the client at its end. In an application, create the client once
and close it once, when the application stops (see [Good practices](#good-practices)).

## What you can do

Each area is an object you reach from `sdk`, from a `Project` or from a `Group`. The
[full list of objects and methods](docs/guide/coverage.md) names every call.

| Area | What it covers |
|---|---|
| **Projects and groups** | load a project or a group by id or path, create, update, archive, unarchive, delete, transfer, share and unshare; fork a project and list its forks; the projects and the direct subgroups of a group |
| **Members and access** | list, load, add (by id or username), update and remove the members of a project or group, with a typed `GitLabAccessLevel`; request, list, approve and deny access requests; share a project or group with a group |
| **Webhooks** | list, load, create (by URL or a client payload), update (URL, name, description, token, SSL verification, events), test, delete the webhooks of a project; the same for a group (Premium) |
| **CI/CD variables** | list, load, create (by key and value, or a client payload), update (value, protected, masked, raw, type, environment scope, description) and delete the variables of a project or group; on a project the lookup, update and delete name the environment scope, with a typed `GitLabVariableType` |
| **Environments and deployments** | list (with the client's filter), load, create, update (URL, tier, description, Kubernetes namespace, Flux path, cluster agent, each clearable where the client allows), stop, delete the environments of a project, with a typed `GitLabEnvironmentTier`; list, load, create, update the status of, approve, reject and delete the deployments of a project or of an environment, with a typed `GitLabDeploymentStatus`; the merge requests of a deployment |
| **Pipeline schedules and triggers** | list, load, create, update (description, ref, cron, time zone, active), take over, run now and delete the pipeline schedules of a project, with their variables (add, load, update, delete); list, load, create (with an optional expiry), update and delete the pipeline triggers of a project |
| **Runners** | list the runners of a project or group (with the client's filter), load a runner by id, enable an existing runner in a project, disable it for a project, update (description, paused, active, tags, run untagged, locked, maximum timeout, maintenance note), delete, list its managers and jobs, and reset the registration token of a project or group or the authentication token of a runner |
| **Job artifacts** | download the artifacts archive of a job, or of the latest successful job of a name on a ref, to a path or a stream; list the artifact tree of a job; keep and delete the artifacts of a job |
| **Packages** | list the packages of a project (with the client's filter) or of a group, load one by id, list its files, download a file to a path or a stream, delete a file or a package, with a typed `GitLabPackageType` and the raw status |
| **Container registry** | list the repositories of a project (with or without their tags) or of a group, reload one, list its tags (each loaded in full), load a tag, delete a tag, a repository, or tags in bulk by regular expression |
| **Deploy keys and tokens** | list, load, add, update, enable and delete the deploy keys of a project (GitLab has no group-level deploy keys in its API); list, load, create and delete the deploy tokens of a project or group, with a typed `GitLabDeployTokenScope` |
| **Protected branches and tags** | list, load, protect (default rules, or who may push and merge or create), allow force pushes, require code owner approval and unprotect the protected branches and the protected tags of a project; the protected branches of a group (Premium); a typed `GitLabProtectedRefAccessLevel` |
| **Releases** | list (with a filter), load, create (for an existing tag, or creating the tag from a ref, or from a client payload), update (name, description, release time, milestones), collect evidence and delete the releases of a project; list, load, add, update and delete the links of a release, with a typed `GitLabReleaseLinkType`; the release of a `Tag` |
| **Milestones** | list (with the client's filter), load, create, update (title, description, due and start date), close, reopen, delete the milestones of a project or group; promote a project milestone to a group milestone; the issues and merge requests of a milestone |
| **Wikis** | list (each page loaded in full), load by slug, create (with an optional typed `GitLabWikiFormat`), update (title, content, format), reload and delete the wiki pages of a project or group (Premium); upload an attachment to the wiki repository |
| **Snippets** | list, load, create (one file, or several through the client payload), read the content of a snippet or of one file, update (title, description, typed `GitLabVisibility`, add, update, delete and move files), reload and delete the snippets of a project and the personal snippets of the signed-in user |
| **Dependencies** | list the dependencies of a project (Ultimate), all or filtered by package manager, with their advisories and licenses; read only |
| **Settings of a project or group** | list, load, add, update and delete the badges of a project or group, with a preview of a badge; the push rules, the access tokens (list, load, create, rotate, revoke, with a typed `GitLabAccessTokenScope`) and the approval rules of a project or group; the remote mirrors, the pull mirror and the approval configuration of a project; the LDAP and SAML group links of a group; download the avatar and upload a file to a project (Premium for push rules, pull mirror, approval rules, the approval configuration and the group links) |
| **Audit events** | list the audit events of a project or group (Premium), all or created between two instants, newest first, and load one by id; read only |
| **Users** | list (with the client's filter), load by id or by username, the profile and the association counts of a user; the SSH keys, email addresses and GPG keys of the signed-in account (list, add, delete) |
| **Project and group lists** | list all projects (owned, starred or member through the client's filter), the personal and starred projects of a user, all groups, the descendant and shared groups of a group, the users, ancestor and invited groups and events of a project, star and unstar, languages, housekeeping, templates |
| **Issues** | create, list with a filter, load by `iid`, update (also confidentiality, milestone and due date), close, reopen, move to another project, delete; list the issues of a group or of the whole instance; time tracking (estimate, spent time), links between issues, participants and the merge requests that close or mention an issue; notes, discussions (threads) and emoji reactions; labels (list with the client's filter, load by name, create, update, delete), with promotion of a project label to a group label |
| **Group labels** | list (with the client's filter), load by name, create, update (name, color, description, archived), subscribe, unsubscribe, delete the labels of a group |
| **Merge requests** | create, list with a filter, load by `iid`, update, close, reopen, merge, approve and withdraw an approval, delete; notes, discussions (threads, diff comments with the client's position) and emoji reactions, draft notes (create, list, load, update, publish one or all, delete), the pipelines and the commits of a merge request; rebase (asynchronous), cancel the automatic merge, create a pipeline, diffs and diff versions, participants, the issues it closes, time tracking, the approval state and approval rules (Premium); list the merge requests of a group or of the whole instance |
| **Pipelines and jobs** | list, load, create a pipeline for a ref, retry, cancel, delete; the jobs of a pipeline, its variables, its trigger jobs and its test report summary; fire a pipeline with a trigger token; retry, cancel, play and erase a job |
| **Code** | files (read, create, update and delete, text or binary), branches (create, protect, unprotect, delete), tags (list with a filter, load, create lightweight or annotated, delete, signature, the tagged commit, the release of a tag), commits (list with a filter, load, diff, cherry-pick, revert, statuses, comments, merge requests, refs, signature, a multi-file commit of text and binary changes) |
| **Repository** | list the tree of a directory at a ref, compare two refs (straight or from the merge base), contributors, merge base, delete merged branches, generate changelog notes, blame of a file or a line range, stream the raw content of a file to a path or a stream |

Not covered: member roles, project import and export, search, group releases, the discussions of commits, snippets and
epics, and everything that has no object. [What the SDK covers](docs/guide/coverage.md#what-is-not-covered) names each
gap, [the areas](docs/guide/areas.md) show the objects with examples, and
[the comparison with gitlab4j-api](docs/guide/gitlab4j-parity.md) says why an operation is not offered. Use
`gitlab-rest-client` for everything else.

## When the SDK does not cover a call

The SDK covers the common work, not every endpoint. For the rest, use `gitlab-rest-client` directly: the `GitLab` client
behind the SDK is yours, so there is no second client, no second credential and no second configuration. Create the
`GitLab` object yourself, hand it to `GitLabSdk.of(...)`, and keep it for the calls that have no SDK object. Both use
the same authentication, retries and rate-limit handling.

```java
try (GitLabClient client = GitLabClients.create(
        GitLabAuthenticationProviders.personalToken(System.getenv("GITLAB_TOKEN")), "my-app/1.0")) {
    GitLab gitLab = GitLab.of(client);
    GitLabSdk sdk = GitLabSdk.of(gitLab);

    Project project = sdk.project("my-group/my-project");
    project.createIssue("Found a bug");                                     // an SDK object

    // no SDK object for the list of uploads: use the client with the same project id
    for (GitLabMarkdownUploadAdmin upload : gitLab.markdownUploads().list(project.id()).all()) {
        System.out.println(upload.filename());
    }
}
```

The client names its resources as `gitLab.<resource>()`, an aggregator for projects, groups and the instance adds
`project()`, `group()` or `instance()`, and the Javadoc of each method names the HTTP request it sends; see the
[`gitlab-rest-client` documentation](https://github.com/piotr-janczukowicz/gitlab-rest-client). What the SDK returns
links back to it as well: every object has `response()`, the complete client record, which you can pass to the client
again. [What the SDK covers](docs/guide/coverage.md) lists every object, so you can check first.

## Conventions

All objects behave the same way, so you learn them once ([in detail](docs/guide/conventions.md)):

- Objects are **immutable**. An operation returns a new object; the old one keeps its old state.
- A **project or group** is addressed by its numeric id or its path (`my-group/my-project`), and by its numeric id after
  it was created, updated, transferred or forked. Issues and merge requests are addressed by their `iid`.
- A **lookup** (`project.issue(42)`, `sdk.user(7)`) returns an `Optional`, empty when GitLab answers 404.
- A **list** is a lazy, single-use `Stream`. Pages are fetched as you consume it, so `limit(...)` stops further requests;
  a transport failure during iteration is an `UncheckedIOException`.
- **Several fields at once** go through `update()`: `issue.update().title("New").labels(List.of("bug")).send()` sends one
  request with only the fields you set. `send()` with nothing set throws `IllegalStateException`.
- **State changes** that are not fields are methods on the object: `close()`, `reopen()`, `merge()`, `retry()`.
- `refresh()` reloads an object and throws `IllegalStateException` when it is gone.
- Where GitLab's list returns a smaller record than a single lookup (merge requests, pipelines, commits, the projects
  and subgroups of a group), the SDK loads each item with one more request as the stream reaches it. The Javadoc says
  so, and `limit(...)` bounds the cost. An item that is gone before it is loaded is skipped.
- A field that GitLab may leave out is an `Optional` (`issue.description()`); a flag that GitLab may leave out reads as
  `false`.
- A state, status, type or level is the client's enum (`issue.state()`, `member.accessLevel()`).
- `IOException` and the client's `GitLabApiException` pass through unchanged.

## Good practices

[Conventions](#conventions) says what the SDK does. This is what to do with it.

- **Create the client once and close it once.** One client per credential, with one `GitLabSdk` on top: the client owns
  the transport and the rate-limit state, so share it for the life of the application, and do not open a client per
  call. Close it when the application stops. The SDK never closes a client you passed in.
- **Keep the object an operation returns.** The object you called it on is not updated; use the result, and call
  `refresh()` only when something else may have changed the object.
- **Use handles, load when you need data.** `sdk.project("my-group/my-project")` costs nothing; call `find()` only for
  the fields the handle does not hold, and read them with `response()`.
- **Always bound a list you read from a large project.** Add `limit(...)` or stop the stream early, and avoid `toList()`
  on a list that can grow, especially one that loads an item per request.
- **Prefer one request over many.** `update()` collects the fields you set and sends them together, instead of one call
  per field.
- **Decide what an empty lookup means.** Handle the `Optional` instead of calling `orElseThrow()` by habit, and catch
  `GitLabApiException` (not found, forbidden, rate limit) at the place where you can act on it.
- **Configure the client, not the SDK.** Retry, backoff and page size are client settings; see
  [Configure the client](#configure-the-client).
- **Give the token what the call needs.** A personal access token with the `api` scope covers everything the SDK does;
  `read_api` covers the reads. A project or group access token covers that project or group only.
- **Keep secrets out of logs.** `response()` of a job, of a pipeline and of a project can carry URLs and variables of
  your instance; log what you need, not the whole record. These are credentials: the secret of a new deploy token
  (`token()`, and the `token()` of its `response()`), the token you set on a webhook (`update().token(...)`), the token
  of a pipeline trigger (`PipelineTrigger.token()`), the registration and authentication tokens of runners
  (`GitLabCiResetTokenResult.token()`, and the `runners_token` in the `response()` of a project or a group), and the value of a
  CI/CD variable (`Variable.value()`, `GroupVariable.value()`, `ScheduleVariable.value()`, `update().value(...)`). The
  artifacts of a job, the files of a package and the images of the container registry can carry credentials too. Store
  secrets in a secret store and never log them. No SDK object overrides `toString()` to print a response (only `WikiPageChanges` and the snippet
  `FileChange` do, and they hold file text), so an object prints no secret; the client's records print a secret as redacted.
- **Try an integration on a throwaway project first.**

## Configure the client

Authentication, retries, page size, the instance and its tier are the client's job, not the SDK's: every object calls
the client you pass to `GitLabSdk.of(...)` (a `GitLabClient`, a `GitLabCaller` or a `GitLab`), so one configuration
covers all of them. The SDK has no configuration of its own, and a call made through an object behaves exactly like the
same call on the client.

```java
GitLabClientConfiguration configuration = GitLabClientConfiguration.builder()
        .baseUri(URI.create("https://gitlab.example.com"))
        .tier(GitLabTier.PREMIUM)
        .build();

try (GitLabClient client = GitLabClients.create(
        GitLabAuthenticationProviders.personalToken(System.getenv("GITLAB_TOKEN")), "my-app/1.0", configuration)) {
    GitLabSdk sdk = GitLabSdk.of(client);
    // use the sdk as usual
}
```

The options are described in the `gitlab-rest-client` documentation:

- [Self-managed GitLab and
  tiers](https://github.com/piotr-janczukowicz/gitlab-rest-client#self-managed-gitlab-and-tiers): the instance root, the
  flavor and the tier guard
- [Pagination](https://github.com/piotr-janczukowicz/gitlab-rest-client/blob/main/docs/guide/pagination.md): page size
  and the page limit; a list of the SDK is a lazy `Stream`, so `limit(...)` stops further page requests too
- [Good to know](https://github.com/piotr-janczukowicz/gitlab-rest-client/blob/main/docs/guide/good-to-know.md): names,
  newer GitLab data and the caveats of GitLab's description
- [Transport guide](https://github.com/piotr-janczukowicz/gitlab-client/blob/main/docs/guide/README.md): configuration,
  authentication, rate limiting and exception handling

## Packages

The entry points (`GitLabSdk`, `Project`, `Group`, `User`, `Me`) are in `io.github.piotr_janczukowicz.gitlab.sdk`. The
other objects are grouped by area in the sub-packages `account`, `approvals`, `audit`, `badges`, `ci`, `code`,
`dependencies`, `deploy`, `discussions`, `environments`, `issues`, `members`, `mergerequests`, `milestones`, `mirrors`,
`packages`, `protection`, `pushrules`, `reactions`, `registry`, `releases`, `repository`, `runners`, `schedules`,
`snippets`, `tokens`, `variables`, `webhooks` and `wikis`.

The `internal` package is not exported by the module and is not part of the API. The module system hides it only on the
module path; on the classpath it is a convention and not a security boundary.

## Disclaimer

The SDK is a thin layer over `gitlab-rest-client`, which is built on the OpenAPI description that GitLab publishes; the
caveats of that project apply here too.

**This SDK is tested with unit tests against recorded and mocked responses. It sends its requests through
`gitlab-rest-client`. Verify the behavior of any operation you depend on before using it in production. This library is
new and not yet proven in production.**

This is an independent project. It is not made, endorsed or sponsored by GitLab Inc.; "GitLab" is a trademark of GitLab
Inc., used here only to say what the library talks to.
