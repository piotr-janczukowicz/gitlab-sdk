package io.github.piotr_janczukowicz.gitlab.sdk.wire;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;

@FunctionalInterface
public interface WireAction {

    void run(GitLabSdk sdk) throws Exception;
}
