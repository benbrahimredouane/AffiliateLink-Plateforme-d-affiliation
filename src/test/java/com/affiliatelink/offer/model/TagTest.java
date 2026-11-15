
package com.affiliatelink.offer.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TagTest {

    @Test
    void shouldNormalizeTagName() {
        Tag tag = new Tag("  Java Spring  ");

        assertThat(tag.getName()).isEqualTo("java spring");
    }

    @Test
    void shouldConsiderTagsWithSameNameEqual() {
        Tag first = new Tag("Java");
        Tag second = new Tag(" java ");

        assertThat(first).isEqualTo(second);
    }

    @Test
    void shouldHaveSameHashCodeForEqualTags() {
        Tag first = new Tag("Java");
        Tag second = new Tag("JAVA");

        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void shouldAvoidDuplicateTagsInASet() {
        Set<Tag> tags = new HashSet<>();

        tags.add(new Tag("Java"));
        tags.add(new Tag(" JAVA "));

        assertThat(tags).hasSize(1);
    }
}
