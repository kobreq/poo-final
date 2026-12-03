package br.edu.ifpr.forum.service;

import br.edu.ifpr.forum.model.Category;
import br.edu.ifpr.forum.model.Reply;
import br.edu.ifpr.forum.model.Thread;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.repository.ReplyRepository;
import br.edu.ifpr.forum.repository.ThreadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReplyServiceTest {

    @Mock
    private ReplyRepository replyRepository;

    @Mock
    private ThreadRepository threadRepository;

    @InjectMocks
    private ReplyService replyService;

    @Test
    void savesAnAnonymousReplyWithItsSessionNumber() {
        Thread thread = new Thread("Título", "Texto", new User("maria", "maria@example.com", "hash"),
                new Category("Geral", "geral", "Assuntos gerais"));
        when(threadRepository.findById(5L)).thenReturn(Optional.of(thread));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reply reply = replyService.create(5L, "  Oi, pessoal!  ", null, 482);

        assertEquals("Oi, pessoal!", reply.getContent());
        assertEquals(482, reply.getAnonymousNumber());
        assertEquals("Anônimo #482", reply.getAuthorName());
        verify(replyRepository).save(any(Reply.class));
    }

    @Test
    void doesNotSaveAnonymousReplyWithoutANumber() {
        assertThrows(IllegalArgumentException.class,
                () -> replyService.create(5L, "Uma resposta", null, null));

        verify(threadRepository, never()).findById(5L);
        verify(replyRepository, never()).save(any(Reply.class));
    }
}
