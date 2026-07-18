package ai.maxclicks.models;

import java.util.List;

/**
 * A stored message template: its content, sender, recipient path, and expected data
 * representation. {@code contentFormat} is {@code mjml}, {@code html}, or {@code null};
 * {@code contentEditor} is {@code rich}, {@code raw}, or {@code null}. {@code content},
 * {@code from}, and {@code communicationTopicId} may be {@code null}.
 */
public record Template(
        String id,
        String createdAt,
        String updatedAt,
        String name,
        String description,
        boolean transactional,
        String contentFormat,
        String contentEditor,
        Content content,
        TemplateFrom from,
        List<String> recipientDataPath,
        List<DataRepresentationProperty> expectedDataRepresentation,
        String communicationTopicId) {

    /** The rendered template content. Either field may be {@code null}. */
    public record Content(String subject, String body) {}
}
