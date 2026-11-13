package io.github.piotr_janczukowicz.gitlab.sdk.reactions;

import static io.github.piotr_janczukowicz.gitlab.sdk.reactions.ReactionsFixtures.award;
import static io.github.piotr_janczukowicz.gitlab.sdk.reactions.ReactionsFixtures.issue;
import static io.github.piotr_janczukowicz.gitlab.sdk.reactions.ReactionsFixtures.mergeRequest;
import static io.github.piotr_janczukowicz.gitlab.sdk.reactions.ReactionsFixtures.note;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Issue;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Note;
import io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequest;
import io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestNote;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ReactionsWireTest {

    private static final String I = "/projects/42/issues/7";
    private static final String M = "/projects/42/merge_requests/7";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Reaction.refresh() of an issue",
                        I + "/award_emoji/9",
                        sdk -> issueReaction(sdk).refresh()),
                delete(
                        "Reaction.delete() of an issue",
                        I + "/award_emoji/9",
                        sdk -> issueReaction(sdk).delete()),
                get(
                        "Reaction.refresh() of an issue note",
                        I + "/notes/5/award_emoji/9",
                        sdk -> issueNoteReaction(sdk).refresh()),
                delete(
                        "Reaction.delete() of an issue note",
                        I + "/notes/5/award_emoji/9",
                        sdk -> issueNoteReaction(sdk).delete()),
                get(
                        "Reaction.refresh() of a merge request",
                        M + "/award_emoji/9",
                        sdk -> mergeRequestReaction(sdk).refresh()),
                delete(
                        "Reaction.delete() of a merge request",
                        M + "/award_emoji/9",
                        sdk -> mergeRequestReaction(sdk).delete()),
                get(
                        "Reaction.refresh() of a merge request note",
                        M + "/notes/5/award_emoji/9",
                        sdk -> mergeRequestNoteReaction(sdk).refresh()),
                delete(
                        "Reaction.delete() of a merge request note",
                        M + "/notes/5/award_emoji/9",
                        sdk -> mergeRequestNoteReaction(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Issue issueOf(final GitLabSdk sdk) {
        return new Issue(sdk.project("42"), issue(7));
    }

    private static MergeRequest mergeRequestOf(final GitLabSdk sdk) {
        return new MergeRequest(sdk.project("42"), mergeRequest(7));
    }

    private static Reaction issueReaction(final GitLabSdk sdk) {
        return new Reaction(issueOf(sdk), award(9, "thumbsup"));
    }

    private static Reaction issueNoteReaction(final GitLabSdk sdk) {
        return new Reaction(new Note(issueOf(sdk), note(5)), award(9, "thumbsup"));
    }

    private static Reaction mergeRequestReaction(final GitLabSdk sdk) {
        return new Reaction(mergeRequestOf(sdk), award(9, "thumbsup"));
    }

    private static Reaction mergeRequestNoteReaction(final GitLabSdk sdk) {
        return new Reaction(new MergeRequestNote(mergeRequestOf(sdk), note(5)), award(9, "thumbsup"));
    }
}
