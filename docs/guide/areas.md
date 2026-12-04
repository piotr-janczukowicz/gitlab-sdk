# Areas

Each area below is an object you reach from `sdk`, from a `Project` or from a `Group`. [What the SDK covers](coverage.md)
lists every object and method, and what is not covered.

Two things to know about the project and group calls: a project or group you transfer is addressed by its numeric id
afterwards, because its path changed, and `project.fork(...)` returns at once while GitLab creates the fork
asynchronously, so the fork may still be importing.

## Members

A member carries a `GitLabAccessLevel` from the REST client.

```java
Member member = project.addMember("ann", GitLabAccessLevel.DEVELOPER);
member = member.update().accessLevel(GitLabAccessLevel.MAINTAINER).expiresAt(LocalDate.of(2027, 3, 1)).send();
project.members().forEach(m -> System.out.println(m.username() + " " + m.accessLevel()));
project.share(9L, GitLabAccessLevel.REPORTER);                                // share with a group
group.share(9L, GitLabAccessLevel.REPORTER);                                  // the same for a group
```

An expiry is set with `expiresAt(...)` and removed with `clearExpiresAt()`; the last call wins. Member roles (Ultimate)
are not covered.

`allMembers()` also lists the members inherited from parent groups. Such a member's `refresh()` loads it from that
list; its `update()` and `remove()` act on direct memberships only, so for a member who belongs only through a parent
group they fail with the client's exception for GitLab's HTTP 404.

## Webhooks

`WebhookEvent` names the events a webhook can be switched on for; `test(...)` takes the REST client's trigger enum. The token is write-only: GitLab never
returns it. URL variables, custom headers and delivery logs are not covered.

As in `github-sdk`, `events(collection)` replaces the subscription: it sends all nine `WebhookEvent` flags, `true` for
the listed events and `false` for the others (an empty collection switches them all off, including the push events
GitLab enables by default). `addEvents(...)` and `removeEvents(...)` send only the named flags, `true` or `false`.

```java
Webhook hook = project.createWebhook("https://ci.example/hook");
hook = hook.update().name("ci").token("s3cret").events(List.of(WebhookEvent.PIPELINE)).send(); // only pipelines
hook = hook.update().addEvents(WebhookEvent.TAG_PUSH).removeEvents(WebhookEvent.PIPELINE).send();
hook.test(GitLabProjectWebhooksCreateTestTrigger.PUSH_EVENTS);
boolean onPush = hook.isEnabledFor(WebhookEvent.PUSH);
group.createWebhook("https://ci.example/group-hook");                   // Premium
```

`createWebhook` has two overloads, one for a URL and one for the client's payload, so a literal `null` needs a cast to
pick one; either overload rejects `null` with a `NullPointerException`.

## CI/CD variables

`project.createVariable("KEY", value)` sends a key and a value; the environment scope, masking, the type and
`maskedAndHidden` go through `createVariable(payload)`. A variable is addressed by its key and its environment scope:
`project.variable("KEY", "production")` narrows the lookup, and a `Variable` loaded that way refreshes, updates and
deletes itself in that scope. `update().environmentScope("staging")` sets a new scope; the old one is still the target.
`value()` is an `Optional` (a hidden variable has none) and is a secret; no `toString()` of the SDK prints it. A stale
scope (the variable was moved to another scope since it was loaded) may make `update()` change a different variable of
the same key: GitLab's documentation says that when the scope of the filter does not exist, the endpoint updates a
variable with the same key but a different scope. Call `refresh()` first when the scope may have changed. GitLab
documents a scope filter for group variables too, but the client does not offer it on the group operations, so
`GroupVariable` works by key alone (see [Conventions](conventions.md)).

```java
Variable v = project.createVariable("DEPLOY_ENV", "staging");
v = v.update().value("production").masked(true).send();
Optional<Variable> prod = project.variable("DEPLOY_ENV", "production");
v.delete();
```

## Environments and deployments

`project.createEnvironment("staging")` sends a name; the URL, the tier and the auto-stop setting go through
`createEnvironment(payload)`. `update()` changes the fields it sets, and the `clear...()` methods
(`clearKubernetesNamespace()`, `clearFluxResourcePath()`, `clearClusterAgentId()`) send JSON `null` through the client's
`OptionalNull`; the last call for a field wins. `environment.deployments()` filters by the environment name and loads
each deployment again, because GitLab lists a summary. A deployment is created and its status set with the REST client's `GitLabDeploymentWriteStatus`. `approve` and `reject` need Premium.

```java
Environment env = project.createEnvironment("staging");
env = env.update().tier(GitLabEnvironmentTier.STAGING).clearKubernetesNamespace().send();
Deployment d = project.createDeployment("staging", sha, "main", GitLabDeploymentWriteStatus.RUNNING);
d = d.updateStatus(GitLabDeploymentWriteStatus.SUCCESS);
env.stop();
```

## Pipeline schedules and triggers

`project.createPipelineSchedule("nightly", "main", "0 1 * * *")` sends a description, a ref and a cron expression as
given; the time zone and the active flag are set with `update()`. GitLab lists a smaller record than a single load, so
each listed schedule is loaded again and one that is gone is skipped. The variables of a schedule come from its own
response (GitLab has no call that lists them), so `variables()` does not reflect changes made since: use `refresh()`.
`lastPipeline()` loads the pipeline through the project, one request per call. `play()` starts a pipeline now. A
trigger's `description()` is an `Optional`, and its `token()` is a secret, as GitLab returns it: for a trigger owned by
someone else GitLab may return a shortened token (not verified).

```java
PipelineSchedule schedule = project.createPipelineSchedule("nightly", "main", "0 1 * * *");
schedule = schedule.update().cronTimezone("Europe/Warsaw").active(true).send();
schedule.createVariable("DEPLOY_ENV", "staging");
PipelineTrigger trigger = project.createPipelineTrigger("deploy hook");
String token = trigger.token();                                         // secret, do not log it
```

## Runners

`sdk.runner(7)` loads a runner by its global id. `project.runners()` and `group.runners()` list the runners, and GitLab
lists a smaller record than a single load, so each listed runner is loaded again (one request per item) and one that is
gone is skipped; each load is `GET /runners/{id}`, which GitLab answers for a token that is not an administrator
(checked for the runners of a project the token owns). `project.enableRunner(id)` enables an existing runner in the project, and
`project.disableRunner(id)` stops the project from using it (`enableRunner` then loads the runner by the id you passed);
`runner.delete()` removes it everywhere. `tags()` returns the tags of the response and `update().tags(...)` takes a
list, which it copies. The registration token of a project or group and the authentication token of a runner come back
as the client's `GitLabCiResetTokenResult`, whose `token()` is a secret and which prints `<redacted>` for it. `type()` is an `Optional<GitLabRunnerType>`.

```java
Runner runner = project.enableRunner(7);
runner = runner.update().paused(true).tags(List.of("docker", "linux")).send();
project.disableRunner(runner.id());
String token = project.resetRunnerRegistrationToken().token();         // secret, do not log it
```

## Job artifacts

`job.downloadArtifacts(path)` writes the artifacts archive of a job to a file: GitLab's body is written to a temporary
file next to the target and moved onto it only when it is complete, so the target never holds a partial download (the
directory must exist, and an existing file is replaced). `job.downloadArtifacts(out)` copies it into your
`OutputStream`, which the SDK never closes and which may hold a partial body when the transfer fails.
`project.downloadArtifacts(ref, jobName, path)` (and the stream form) fetches the artifacts of the latest successful job
of that name on a ref; a ref such as `feature/x` is passed on unchanged. `job.artifactTree()` and
`job.artifactTree(path, isRecursive)` list the artifacts as the client's `GitLabCiJobArtifactEntry` records, the first page
when you call and the later ones as you consume the stream. `job.keepArtifacts()` returns the job GitLab answers with,
and `job.deleteArtifacts()` deletes them. The calls use the client's own authentication. Artifacts may contain secrets:
the SDK writes only where you say, so choose the target accordingly.

```java
Path archive = job.downloadArtifacts(Path.of("build", "artifacts.zip"));
job.artifactTree("reports", true).forEach(entry -> System.out.println(entry.path()));
Job kept = job.keepArtifacts();
long bytes = project.downloadArtifacts("main", "build", out);
```

## Packages and the container registry

`project.packages()` and `group.packages()` list packages (the filter overloads take the client's filters), and
`project.projectPackage(id)` loads one. The object is `ProjectPackage`, because `Package` would shadow
`java.lang.Package`. `package.type()` is a `GitLabPackageType`; the status is the raw
string. `package.files()` lists the files lazily, and `file.download(path)` or `file.download(out)` write a file: the
path form never leaves a partial file, the stream form is never closed by the SDK. Package files and images can
contain secrets: the SDK writes only where you say. `project.registryRepositories()` (or
`registryRepositories(true)` to ask for the tags) and `group.registryRepositories()` list repositories;
`repository.tags()` loads each listed tag again, because the list holds a smaller record (one request per tag; a tag
that is gone is skipped). A tag name with a colon or a slash is passed to the client unchanged.
`repository.deleteTags(filter)` deletes by regular expression through the client's filter: check the expression, a
deleted tag cannot be recovered. A package or repository from a project list answers `project()` with that project;
one from a group list answers a handle of the project named by its `project_id`. Neither makes a request (see
[Conventions](conventions.md)); `file.projectPackage()` returns the package a file belongs to.

```java
ProjectPackage pkg = project.projectPackage(5).orElseThrow();
pkg.files().forEach(file -> System.out.println(file.fileName()));
Path saved = pkg.files().findFirst().orElseThrow().download(Path.of("build", "lib.tgz"));
RegistryRepository repo = project.registryRepositories().findFirst().orElseThrow();
Optional<RegistryTag> tag = repo.tag("v1.0");
if (tag.isPresent()) {
    tag.get().delete();
}
```

## Deploy keys and tokens

A project has deploy keys and deploy tokens; a group has deploy tokens only, because GitLab's API has no group-level
deploy keys. The secret of a token is returned once, by the call that creates it, and `toString()` never prints it.

```java
DeployKey key = project.addDeployKey("ci", "ssh-ed25519 AAAA... ci", true);
key = key.update().title("ci-runner").canPush(false).send();
CreatedDeployToken created = project.createDeployToken("registry", GitLabDeployTokenScope.READ_REGISTRY);
String secret = created.token();                                        // the only time it is available
group.createDeployToken("packages", GitLabDeployTokenScope.READ_PACKAGE_REGISTRY);
```

## Protected branches and tags

`GitLabProtectedRefAccessLevel` names who may push, merge or create: nobody, developers, maintainers or administrators. The access
lists show the role-based rules only. Rules of a user, a group, a deploy key or a member role are not wrapped: they are
skipped in the lists (GitLab sends a level with them, which would look like a role rule) and stay available from
`response()`. The v1 `Branch.protect()` stays the quick way
to protect an existing branch with the default rules.

```java
ProtectedBranch main = project.protectBranch("main", GitLabProtectedRefAccessLevel.MAINTAINER, GitLabProtectedRefAccessLevel.DEVELOPER);
main = main.allowForcePush(true);                                       // the answer of GitLab is the new object
project.protectTag("v*", GitLabProtectedRefAccessLevel.MAINTAINER);
group.protectBranch("release/*");                                       // Premium
```

## Tags

`project.tags()`, `project.tag(name)`, `project.createTag(name, ref)` (lightweight) and
`project.createTag(name, ref, message)` (annotated) work on the tags of a project; a tag name may contain slashes. A
listed tag is the same record as a loaded one, so it costs no extra request, but `tag.commit()` and `tag.release()` each
cost one more `GET`. `tag.signature()` returns the client's record, and `tag.delete()` removes the tag.

```java
Tag tag = project.createTag("v1.0", "main");
Optional<Commit> commit = tag.commit();                                 // one extra GET
Optional<Release> release = tag.release();                              // one extra GET, empty on 404
```

## Releases

A release is addressed by the name of its tag, which may contain slashes (`v1.0/rc`). `createRelease(tag)` makes a
release for an existing tag, `createRelease(tag, ref)` lets GitLab create the tag from a ref, and
`createRelease(payload)` takes the client's payload for the name, description, milestones, assets and release time.
`delete()` removes the release, not the tag. Group releases, release asset sources and the typed latest-release getter
are not covered; the `milestoneIds` and `assets` of a release stay reachable through the payload overload.
`createRelease` has two single-argument overloads (a tag name and the client's payload), so a literal `null` needs a cast.
The update builder takes a value, never `null`; an empty description is sent as given (see
[Conventions](conventions.md)). `ReleaseLink.type()` is an
`Optional`, empty when GitLab sends no type.

```java
Release release = project.createRelease("v1.0", "main");
release = release.update().name("One point oh").description("Notes").send();
ReleaseLink link = release.createLink("binary", "https://dl.example/app.zip");
link = link.update().type(GitLabReleaseLinkType.PACKAGE).send();
Optional<Release> tagged = project.tag("v1.0").orElseThrow().release();
```

## Milestones

A milestone is addressed by its id (not its `iid`). Dates are `LocalDate`s: `dueDate()` and `startDate()` are empty when
GitLab sends none, and the update builder takes `LocalDate`s, sent as `yyyy-MM-dd`. `close()` and `reopen()` change the
state. `createMilestone(payload)` on a project or a group takes the client's payload for the description and the dates, so
a literal `null` needs a cast. `issues()` and `mergeRequests()` load each item with one more request as the stream
reaches it, through the project the item belongs to, so the items listed from a group milestone are loaded through their
own projects. Burndown events and clearing a date are not covered: the update builder takes a `LocalDate`, never `null`.
An empty description is sent as given (see [Conventions](conventions.md)). `promote()` exists on project milestones only
and returns nothing.

```java
Milestone milestone = project.createMilestone("v1.0");
milestone = milestone.update().dueDate(LocalDate.of(2026, 12, 31)).send();
long open = milestone.issues().count();
milestone.promote();
GroupMilestone shared = group.milestones().findFirst().orElseThrow().close();
```

## Labels

A project `Label` and a group `GroupLabel` are addressed by name; `project.createLabel(name, color)` and
`group.createLabel(name, color)` create them, and a `GroupLabel` can also be subscribed to and unsubscribed from.
`label.promote()` turns a project label into a group label and returns the `GroupLabel`. It first sends
`GET /projects/{id}` to find the group from the project's namespace, then the promotion, so a project that cannot be
loaded promotes nothing; for a project in a user namespace the promotion is sent and GitLab's rejection passes through
as the client's exception. Label priority is not covered, and a group label has none.

```java
GroupLabel shared = group.createLabel("bug", "#d9534f").update().description("Something broke").send();
GroupLabel promoted = project.createLabel("ui", "#428bca").promote();
```

## Discussions

`issue.discussions()` and `mergeRequest.discussions()` list the threads lazily; `discussion(id)` loads one and
`startDiscussion(body)` opens one. A discussion carries its notes (`Note` or `MergeRequestNote`, so editing or deleting
a reply uses those objects), and `reply(body)`, `resolve()` and `unresolve()` change the thread. `resolve()` returns the
discussion GitLab answers with; GitLab only resolves merge request threads and resolvable issue threads, and its refusal
passes through. A diff comment is started with `mergeRequest.startDiscussion(payload)`, where the client's payload carries
the `position`; that method overloads `startDiscussion(body)`, so a literal `null` needs a cast. Commit, snippet and
epic discussions, editing or deleting a reply through the discussion endpoints, and building the `position`, are not
covered.

```java
IssueDiscussion thread = issue.startDiscussion("Can we reproduce this?");
Note reply = thread.reply("Yes, on 1.2");
thread = thread.resolve();
```

## Draft notes

A merge request has draft notes: `mergeRequest.draftNotes()` lists yours (one request), `draftNote(id)` loads one, and
`createDraftNote(note)` adds one. A `DraftNote` is changed with `update().note(text).send()`, published with `publish()`
or removed with `delete()`; `mergeRequest.publishDraftNotes()` publishes all of them. A published draft note is no
longer a draft, so `refresh()` then throws `IllegalStateException` (this assumes that GitLab answers 404 for it). `createDraftNote` and `publishDraftNotes` have an overload for the client's payload (a reply,
a diff `position`, a reviewer state), so a literal `null` needs a cast. Building the `position` and clearing a position
are not covered.

```java
DraftNote draft = mergeRequest.createDraftNote("This loop looks off");
draft = draft.update().note("This loop is O(n^2)").send();
mergeRequest.publishDraftNotes();
```

## Emoji reactions

`issue.reactions()`, `note.reactions()`, `mergeRequest.reactions()` and `mergeRequestNote.reactions()` list the
reactions lazily, and `react(name)` adds one with an emoji name such as `thumbsup`. A `Reaction` has `id()`, `name()`,
`user()`, `createdAt()`, `refresh()` and `delete()`; it has no `issue()` or `mergeRequest()` to navigate back (see
[Conventions](conventions.md)). Reacting twice with the same emoji is not checked first: GitLab's error passes through.
Snippet and epic-note reactions are not covered.

```java
Reaction reaction = issue.react("thumbsup");
reaction.delete();
```

## Wikis

`project.wiki()` and `group.wiki()` return a `Wiki` without a request; a group wiki needs Premium (GitLab is expected
to answer 403 or 404 on a lower tier). `wiki.all()` lists the pages: GitLab lists every page in one response without
its content, so each page is loaded again as the stream reaches it (one request per page, and a page that is gone is
skipped). `wiki.find(slug)` loads one page, empty when GitLab answers 404 (expected in some cases where the wiki is not
available); a 403 or the client's `GitLabTierException` passes through. A slug is passed as GitLab returns it, not
URL-encoded: `dir/page` stays as it is and the client encodes it. GitLab derives the slug from the title, so
`page.update().title(...).send()` targets the old slug and returns the page with its new one. An update needs the title or the content: `send()` with only `format(...)` set throws `IllegalStateException`
before a request. `content()`, `format()` (a `GitLabWikiFormat`) and `encoding()`
are `Optional`, and `frontMatter()` is an immutable copy of the parsed front matter, empty when there is none.
`wiki.uploadAttachment(fileName, bytes)` (or with a branch) uploads a file and returns the client's
`GitLabWikiAttachment`, whose `link().markdown()` goes into a page; GitLab offers no call that removes an upload. Page
content can hold anything the user wrote, so no SDK `toString()` prints it.

```java
Wiki wiki = project.wiki();
WikiPage page = wiki.create("guides/setup", "# Setup", GitLabWikiFormat.MARKDOWN);
page = page.update().content("# Setup\n\nRun the installer.").send();
wiki.find("guides/setup").ifPresent(found -> System.out.println(found.content().orElse("")));
GitLabWikiAttachment upload = wiki.uploadAttachment("diagram.png", bytes);
page.delete();
```

## Snippets

`project.snippets()` returns the `ProjectSnippets` of a project and `sdk.snippets()` the `PersonalSnippets` of the
signed-in user, both without a request. `all()` lists them (`GET /snippets` for the personal ones: the user's own
snippets), `find(id)` loads one (empty when GitLab answers 404, a 403 passes through; a personal `find` is expected to
load any snippet the user can see, which can be a project snippet: its `update()` and `delete()` then go to
`/snippets/{id}`, not verified for a project snippet), and `create(title, visibility, filePath, content)` creates a
snippet with one file; `create(payload)` passes the client's payload through for several files or a description. The SDK
always sends files as the `files` array, never the `content` and `file_name` parameters, which GitLab deprecates. A
`Snippet` (project) and a `PersonalSnippet` give `title()`, `description()`, `visibility()` (a
`GitLabVisibility`), `author()`, `webUrl()` and `files()` (a `SnippetFile` per
entry: `path()` and `rawUrl()`; empty for a legacy single-file snippet). `fetchContent()` reads the snippet as text; for a
snippet with several files GitLab is expected to return one file only (which one is unchecked), so read each file with
`files()` and `fetchFileContent(path, ref)`. The ref is any branch, tag or commit; usually the default branch, which the
`rawUrl()` of a file shows (as in `.../-/snippets/1/raw/main/add.rb`). Both reads decode binary content as UTF-8,
and a 404 is the client's `GitLabNotFoundException`, not empty. `update()` collects the title, description, visibility
and file changes (`createFile`, `updateFile`, `deleteFile`, `moveFile(previousPath, path)`), sent in call order by
`send()`. A `Snippet` returns its handle from `snippets()` and its project from `project()`; a `PersonalSnippet` returns its handle from `snippets()`. Snippet
content can hold anything the user wrote, so no SDK `toString()` prints it.

```java
Snippet snippet = project.snippets().create("setup", GitLabVisibility.PRIVATE, "setup.sh", "./configure");
snippet = snippet.update().createFile("docs/README.md", "# Setup").moveFile("setup.sh", "bin/setup.sh").send();
System.out.println(snippet.fetchFileContent("bin/setup.sh", "main")); // branch name expected
sdk.snippets().all().forEach(mine -> System.out.println(mine.title()));
snippet.delete();
```

## Dependencies

`project.dependencies()` returns the `Dependencies` of a project without a request. It is an Ultimate feature: GitLab
is expected to answer 403 or 404 on a lower tier, and a client configured with a lower tier refuses the call with the
client's `GitLabTierException` before a request. `all()` lists the dependencies (`GET /projects/{id}/dependencies`), and
`all(first, more...)` only those of the given package managers (the client's
`GitLabProjectDependenciesListPackageManager`; a `null` throws before a request). GitLab has no call that loads one
dependency, so a `Dependency` is a value, with no `find` and no `refresh()`. It gives `name()`, `version()`,
`packageManager()` (the raw name, while the filter of `all(first, more...)` takes the client's enum, so a name the enum
does not know is still read), `filePath()`, `isMalware()`, `vulnerabilities()` and
`licenses()` (the client's records, immutable, empty when GitLab sends none) and `project()`. The `vulnerabilities()` are
the advisories GitLab matched to the dependency, not SDK vulnerability objects: the vulnerabilities REST API is not
offered.

```java
project.dependencies().all(GitLabProjectDependenciesListPackageManager.NPM).forEach(dependency ->
        System.out.println(dependency.name() + " " + dependency.version().orElse("?")
                + ": " + dependency.vulnerabilities().size() + " advisories"));
```

## Audit events

`project.auditEvents()` and `group.auditEvents()` return the `AuditEvents` of a project or group without a request.
They are a Premium feature: GitLab is expected to answer 403 or 404 on a lower tier, and a client configured with a
lower tier refuses the call with the client's `GitLabTierException` before a request. `all()` lists the events and
`createdBetween(after, before)` those created in a range (both bounds inclusive per the GitLab docs, both required;
`after` later than `before` throws `IllegalArgumentException` before a request). The bounds are sent in the docs'
format `YYYY-MM-DDTHH:MM:SSZ`, because a fraction is not verified to be accepted: the range is widened to whole
seconds (`after` rounded down, `before` rounded up), so GitLab may return events up to one second outside the
requested bounds; filter on `createdAt()` for exactness. Lists walk by keyset pagination
(`order_by=id`, `sort=desc`), the only keyset order the GitLab REST docs list for audit events, so events come newest
first; offset paging, which GitLab deprecates, is never sent. `find(id)` loads one event, empty on a 404 (a 403 or
the client's `GitLabTierException` passes through). Per the GitLab docs a project Developer and a group Developer or
Maintainer see only the events of their own actions, and loading one group event needs the Owner role. An
`AuditEvent` gives `id()`, `authorId()`, `entityId()`, `entityType()`, `eventName()`, `createdAt()`, `details()` (an
immutable copy of what GitLab recorded, empty when absent) and `auditEvents()`; events do not change, so it has no
`refresh()`. The details can hold names, e-mail and IP addresses, so no SDK `toString()` prints them.

```java
Instant now = Instant.now();
project.auditEvents().createdBetween(now.minus(Duration.ofDays(1)), now).limit(20).forEach(event ->
        System.out.println(event.id() + " " + event.createdAt().map(Instant::toString).orElse("?")
                + " " + event.details().getOrDefault("change", "")));
```
