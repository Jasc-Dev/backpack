package com.backpack.api.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class WikiLinkParserTest {

    @Test
    void returnsEmptySetForBlankContent() {
        assertThat(WikiLinkParser.extractTargets("")).isEmpty();
        assertThat(WikiLinkParser.extractTargets(null)).isEmpty();
    }

    @Test
    void extractsSimpleLink() {
        assertThat(WikiLinkParser.extractTargets("See [[Project Ideas]] for more."))
                .containsExactly("Project Ideas");
    }

    @Test
    void extractsPipedLinkTargetIgnoringLabel() {
        assertThat(WikiLinkParser.extractTargets("See [[Project Ideas|ideas]]."))
                .containsExactly("Project Ideas");
    }

    @Test
    void deduplicatesRepeatedTargets() {
        assertThat(WikiLinkParser.extractTargets("[[A]] and [[B]] and [[A]] again"))
                .containsExactly("A", "B");
    }
}
