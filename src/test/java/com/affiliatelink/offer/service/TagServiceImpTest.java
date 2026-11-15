
package com.affiliatelink.offer.service;

import com.affiliatelink.offer.model.Tag;
import com.affiliatelink.offer.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TagServiceImpTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagServiceImp tagService;

    @Test
    void shouldNormalizeTagNamesBeforeSaving() {
        Set<String> names = Set.of(" Java ", "SPRING");

        when(tagRepository.findByName("java"))
                .thenReturn(Optional.of(new Tag("java")));

        when(tagRepository.findByName("spring"))
                .thenReturn(Optional.of(new Tag("spring")));

        Set<Tag> result = tagService.resolve(names);

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("java", "spring");

        verify(tagRepository).insertIfNotExists("java");
        verify(tagRepository).insertIfNotExists("spring");
    }

    @Test
    void shouldRemoveDuplicateNamesAfterNormalization() {
        Set<String> names = Set.of("Java", " JAVA ", "java");

        when(tagRepository.findByName("java"))
                .thenReturn(Optional.of(new Tag("java")));

        Set<Tag> result = tagService.resolve(names);

        assertThat(result).hasSize(1);

        verify(tagRepository, times(1)).insertIfNotExists("java");
        verify(tagRepository, times(1)).findByName("java");
    }

    @Test
    void shouldReturnEmptySetWhenNoTagsAreProvided() {
        Set<Tag> result = tagService.resolve(Set.of());

        assertThat(result).isEmpty();

        verifyNoInteractions(tagRepository);
    }
}
