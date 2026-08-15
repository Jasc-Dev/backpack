package com.backpack.api.domain;

import java.time.Instant;
import java.util.Set;

/**
 * Core note entity. Deliberately framework-free: no Spring or persistence
 * annotations here, so domain rules stay testable without a Spring context
 * and independent of whether notes end up in Postgres, DynamoDB, or an
 * in-memory map (see infrastructure/persistence).
 */
public record Note(
        String id,
        String title,
        String path,
        String content,
        Set<String> tags,
        Set<String> links,
        Instant createdAt,
        Instant updatedAt
) {

    public Note {
        tags = tags == null ? Set.of() : Set.copyOf(tags);
        links = links == null ? Set.of() : Set.copyOf(links);
    }

    /** Returns a copy of this note with new content, tags, links, and updatedAt. */
    public Note withContent(String newContent, Set<String> newTags, Instant now) {
        return new Note(
                id,
                title,
                path,
                newContent,
                newTags,
                WikiLinkParser.extractTargets(newContent),
                createdAt,
                now
        );
    }
}
