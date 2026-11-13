package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreateEncoding;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreatePayload;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdateEncoding;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdatePayloadBuilder;
import io.github.piotr_janczukowicz.util.EncodingUtils;

/** Builds the payloads the client takes to create or update a repository file. */
public final class FilePayloads {

    private static final String BRANCH = "branch";
    private static final String MESSAGE = "message";
    private static final String CONTENT = "content";

    private FilePayloads() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Builds the payload that creates a file with text content.
     *
     * @param branch the branch to commit to
     * @param content the content, sent as text; may be empty
     * @param message the commit message
     * @return the payload
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static GitLabProjectRepositoryFilesCreatePayload create(
            final String branch, final String content, final String message) {
        return GitLabProjectRepositoryFilesCreatePayloadBuilder.builder()
                .branch(requireNotBlank(branch, BRANCH))
                .commitMessage(requireNotBlank(message, MESSAGE))
                .content(requireNonNull(content, CONTENT))
                .build();
    }

    /**
     * Builds the payload that creates a file with binary content, sent Base64-encoded.
     *
     * @param branch the branch to commit to
     * @param content the content; may be empty
     * @param message the commit message
     * @return the payload
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static GitLabProjectRepositoryFilesCreatePayload create(
            final String branch, final byte[] content, final String message) {
        return GitLabProjectRepositoryFilesCreatePayloadBuilder.builder()
                .branch(requireNotBlank(branch, BRANCH))
                .commitMessage(requireNotBlank(message, MESSAGE))
                .content(EncodingUtils.encodeBase64(requireNonNull(content, CONTENT)))
                .encoding(GitLabProjectRepositoryFilesCreateEncoding.BASE64)
                .build();
    }

    /**
     * Builds the payload that updates a file with text content.
     *
     * @param branch the branch to commit to
     * @param content the content, sent as text; may be empty
     * @param message the commit message
     * @return the payload
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static GitLabProjectRepositoryFilesUpdatePayload update(
            final String branch, final String content, final String message) {
        return GitLabProjectRepositoryFilesUpdatePayloadBuilder.builder()
                .branch(requireNotBlank(branch, BRANCH))
                .commitMessage(requireNotBlank(message, MESSAGE))
                .content(requireNonNull(content, CONTENT))
                .build();
    }

    /**
     * Builds the payload that updates a file with binary content, sent Base64-encoded.
     *
     * @param branch the branch to commit to
     * @param content the content; may be empty
     * @param message the commit message
     * @return the payload
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static GitLabProjectRepositoryFilesUpdatePayload update(
            final String branch, final byte[] content, final String message) {
        return GitLabProjectRepositoryFilesUpdatePayloadBuilder.builder()
                .branch(requireNotBlank(branch, BRANCH))
                .commitMessage(requireNotBlank(message, MESSAGE))
                .content(EncodingUtils.encodeBase64(requireNonNull(content, CONTENT)))
                .encoding(GitLabProjectRepositoryFilesUpdateEncoding.BASE64)
                .build();
    }
}
