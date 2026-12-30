# gitlab-sdk

Java 21 object layer over [gitlab-rest-client](https://github.com/piotr-janczukowicz/gitlab-rest-client): objects that
carry methods which call the GitLab REST API, such as `project.createIssue(...)` and `issue.close()`.

[![Maven Central](https://img.shields.io/maven-central/v/io.github.piotr-janczukowicz/gitlab-sdk)](https://central.sonatype.com/artifact/io.github.piotr-janczukowicz/gitlab-sdk)
![Java 21](https://img.shields.io/badge/Java-21-orange.svg)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Build](https://github.com/piotr-janczukowicz/gitlab-sdk/actions/workflows/main.yml/badge.svg)](https://github.com/piotr-janczukowicz/gitlab-sdk/actions/workflows/main.yml)
[![Codacy Coverage](https://app.codacy.com/project/badge/Coverage/2a8fe68deaa74a478f9f95c1f2d8c19c)](https://app.codacy.com/gh/piotr-janczukowicz/gitlab-sdk/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_coverage)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/2a8fe68deaa74a478f9f95c1f2d8c19c)](https://app.codacy.com/gh/piotr-janczukowicz/gitlab-sdk/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)

## Why this library

- **Objects instead of coordinates.** An issue knows its project, so `issue.comment("Thanks")` needs no project id and
  no issue number.
- **What GitLab holds, not a copy.** Every operation returns a new immutable object built from GitLab's answer.
- **No hidden requests.** Every network call is a visible method call. What you only name, such as
  `sdk.project("my-group/my-project")` or the assignees of an issue, is a handle and costs nothing until you load it.
- **The client stays within reach.** Every object has `response()`, the complete `gitlab-rest-client` record, and the
  `GitLab` client you passed in covers everything the objects do not.
- **Small on purpose.** Synchronous REST only: no async API and no GraphQL.

## Comparison with gitlab4j-api

[gitlab4j-api](https://github.com/gitlab4j/gitlab4j-api) is the long-established Java library for GitLab and a fine
choice. The gitlab4j column is taken from its README for version 6.3.0.

| | gitlab-sdk | gitlab4j-api |
|---|---|---|
| Style | Objects with methods, on top of a typed client generated from GitLab's OpenAPI description | API classes with methods that take ids as arguments |
| Objects | Immutable; an operation returns a new object built from GitLab's answer, and `response()` gives the full typed record | Its own model classes |
| Escape hatch | The `gitlab-rest-client` is underneath, so any operation without an object is one call away | Its own API |
| Java | 21 | 11 |
| Maturity | New; unit-tested; not yet proven in production; see the [Disclaimer](#disclaimer) | Long-established and widely used |

Choose gitlab4j-api if you need Java 11 or a library with a long track record. Choose this SDK if you want objects that
carry their operations, immutable and built over a client that follows GitLab's own description, with the full typed
response always within reach.

## Install

**Requirements:** Java 21. The library is a Java module, `io.github.piotr_janczukowicz.gitlabsdk`, and also works on the
class path. It depends on `gitlab-rest-client`, which Maven brings in.

```xml
<dependency>
    <groupId>io.github.piotr-janczukowicz</groupId>
    <artifactId>gitlab-sdk</artifactId>
    <version>LATEST_VERSION</version>
</dependency>
```

Replace `LATEST_VERSION` with the newest entry on the
[releases page](https://github.com/piotr-janczukowicz/gitlab-sdk/releases). The versions follow `gitlab-rest-client`:
SDK `19.8.N` pairs with `gitlab-rest-client` `19.8.N`. The library is new and not yet proven in production; see the
[Disclaimer](#disclaimer).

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

[What the SDK covers](docs/guide/coverage.md) lists every object and method, by area.

## Conventions

All objects behave the same way, so you learn them once ([in detail](docs/guide/conventions.md)).

**Objects**

- Objects are **immutable**. An operation returns a new object; the old one keeps its old state, and `refresh()`
  reloads it (`IllegalStateException` when it is gone).
- **Several fields at once** go through `update()`: `issue.update().title("New").labels(List.of("bug")).send()` sends
  one request with only the fields you set.
- **State changes** that are not fields are methods: `close()`, `reopen()`, `merge()`, `retry()`.
- A **project or group** is addressed by its numeric id or its path (`my-group/my-project`); issues and merge requests
  by their `iid`.

**Lookups and lists**

- A **lookup** (`project.issue(42)`, `sdk.user(7)`) returns an `Optional`, empty when GitLab answers 404.
- A **list** is a lazy, single-use `Stream`: pages are fetched as you consume it, so `limit(...)` stops further
  requests.
- Where GitLab lists a smaller record than a lookup returns (merge requests, pipelines, commits), the SDK loads each
  item with one more request as the stream reaches it; the Javadoc says so.

**Types**

- Something the SDK has a class for comes back as that class. When GitLab sent only a summary (`issue.assignees()`,
  `runner.jobs()`), it is a **handle**: its identity, listings and actions work at once, `find()` loads it, and its
  other accessors throw `IllegalStateException` until then.
- A field GitLab may leave out is an `Optional`; a missing flag reads as `false`. States, statuses, types, levels,
  filters, payloads and plain value records are the client's types.
- `IOException` and the client's `GitLabApiException` pass through unchanged.

## Good practices

- **Create the client once and close it once.** One client per credential, with one `GitLabSdk` on top, shared for the
  life of the application. The SDK never closes a client you passed in.
- **Load only when you need data.** A handle costs nothing; call `find()` only for the fields it does not hold.
- **Always bound a list you read from a large project.** Add `limit(...)` or stop the stream early, and avoid `toList()`
  on a list that can grow, especially one that loads an item per request.
- **Prefer one request over many.** `update()` and `newCommit(branch, message)` collect changes and send them together.
- **Decide what an empty lookup means.** Handle the `Optional` instead of calling `orElseThrow()` by habit, and catch
  `GitLabApiException` (not found, forbidden, rate limit) where you can act on it.
- **Give the token what the call needs.** A personal access token with the `api` scope covers everything the SDK does;
  `read_api` covers the reads. A project or group access token covers that project or group only.
- **Keep secrets out of logs.** Tokens, CI/CD variable values and the `response()` of jobs, pipelines and projects can
  carry credentials; [the list](docs/guide/conventions.md#secrets) names each. Log what you need, not whole records.
- **Try an integration on a throwaway project first.**

## Using the client directly

The SDK covers the common work, not every endpoint. The `GitLab` client behind it is yours: create it, hand it to
`GitLabSdk.of(...)`, and keep it for the calls that have no SDK object. There is no second client, credential or
configuration, and a call made through an object behaves exactly like the same call on the client.

```java
GitLabClientConfiguration configuration = GitLabClientConfiguration.builder()
        .settings(settings -> settings.baseUri(URI.create("https://gitlab.example.com")))
        .tier(GitLabTier.PREMIUM)
        .build();

try (GitLabClient client = GitLabClients.create(
        GitLabAuthenticationProviders.personalToken(System.getenv("GITLAB_TOKEN")), "my-app/1.0", configuration)) {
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

The client names its resources as `gitLab.<resource>()`, and the Javadoc of each method names the HTTP request it
sends. Every SDK object's `response()` is a client record you can pass back to the client. Its options are described in
the client documentation:

- [`gitlab-rest-client`](https://github.com/piotr-janczukowicz/gitlab-rest-client): resources,
  [self-managed GitLab and tiers](https://github.com/piotr-janczukowicz/gitlab-rest-client#self-managed-gitlab-and-tiers),
  [pagination](https://github.com/piotr-janczukowicz/gitlab-rest-client/blob/main/docs/guide/pagination.md) and
  [good to know](https://github.com/piotr-janczukowicz/gitlab-rest-client/blob/main/docs/guide/good-to-know.md)
- [Transport guide](https://github.com/piotr-janczukowicz/gitlab-client/blob/main/docs/guide/README.md): configuration,
  authentication, retries, rate limiting and exception handling

## Disclaimer

The SDK is a thin layer over `gitlab-rest-client`, which is built on the OpenAPI description that GitLab publishes; the
caveats of that project apply here too.

**This SDK is tested with unit tests against recorded and mocked responses. It sends its requests through
`gitlab-rest-client`. Verify the behavior of any operation you depend on before using it in production. This library is
new and not yet proven in production.**

This is an independent project. It is not made, endorsed or sponsored by GitLab Inc.; "GitLab" is a trademark of GitLab
Inc., used here only to say what the library talks to.

## License

[MIT](LICENSE)
