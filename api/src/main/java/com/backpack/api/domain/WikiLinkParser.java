package com.backpack.api.domain;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts {@code [[wiki link]]} targets from Markdown note content.
 *
 * Mirrors the client-side parser in web/app/lib/links.ts; keep the two in
 * sync if the link syntax changes. This is the server-side source of
 * truth used to populate {@link Note#links} on save.
 */
public final class WikiLinkParser {

    private static final Pattern WIKI_LINK = Pattern.compile("\\[\\[([^\\]|]+)(?:\\|([^\\]]+))?]]");

    private WikiLinkParser() {
    }

    /** Returns the de-duplicated set of link targets found in {@code content}, in order of first appearance. */
    public static Set<String> extractTargets(String content) {
        if (content == null || content.isBlank()) {
            return Set.of();
        }
        Set<String> targets = new LinkedHashSet<>();
        Matcher matcher = WIKI_LINK.matcher(content);
        while (matcher.find()) {
            targets.add(matcher.group(1).trim());
        }
        return targets;
    }
}
