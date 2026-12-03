package br.edu.ifpr.forum.service;

import br.edu.ifpr.forum.model.Reply;
import br.edu.ifpr.forum.model.Thread;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.repository.ReplyRepository;
import br.edu.ifpr.forum.repository.ThreadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final ThreadRepository threadRepository;

    public ReplyService(ReplyRepository replyRepository, ThreadRepository threadRepository) {
        this.replyRepository = replyRepository;
        this.threadRepository = threadRepository;
    }

    public List<Reply> findByThread(Long threadId) {
        return replyRepository.findAllByThreadIdOrderByCreatedAtAsc(threadId);
    }

    @Transactional
    public Reply create(Long threadId, String content, User user, Integer anonymousNumber) {
        if (user == null && anonymousNumber == null) {
            throw new IllegalArgumentException("Respostas anônimas precisam de um número de sessão.");
        }
        Thread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("Discussão não encontrada."));
        return replyRepository.save(new Reply(content.trim(), user, thread, user == null ? anonymousNumber : null));
    }
}
