package br.edu.ifpr.forum.service;

import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.repository.CategoryRepository;
import br.edu.ifpr.forum.repository.ThreadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class ThreadServiceTest {

    @Mock
    private ThreadRepository threadRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ThreadService threadService;

    @Test
    void doesNotLetAUserEditAnotherUsersThread() {
        User user = new User("ana", "ana@example.com", "hash");
        when(threadRepository.findByIdAndUserId(12L, null)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> threadService.update(12L, "Novo título", "Novo texto", 1L, user));

        verify(categoryRepository, never()).findById(1L);
    }

    @Test
    void doesNotLetAUserDeleteAnotherUsersThread() {
        User user = new User("ana", "ana@example.com", "hash");
        when(threadRepository.findByIdAndUserId(12L, null)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> threadService.delete(12L, user));

        verify(threadRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void searchesTitlesAndContentWithinTheSelectedCategory() {
        when(threadRepository.search("tecnologia", "spring")).thenReturn(List.of());

        assertEquals(List.of(), threadService.findAll(" tecnologia ", "  spring  "));

        verify(threadRepository).search("tecnologia", "spring");
    }

    @Test
    void ignoresABlankSearchAndKeepsTheCategoryFilter() {
        when(threadRepository.findAllByCategorySlugOrderByCreatedAtDesc("estudos")).thenReturn(List.of());

        assertEquals(List.of(), threadService.findAll("estudos", "  "));

        verify(threadRepository).findAllByCategorySlugOrderByCreatedAtDesc("estudos");
    }
}
