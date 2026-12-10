package br.edu.ifpr.forum.repository;

import br.edu.ifpr.forum.model.Reply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReplyRepository extends JpaRepository<Reply, Long> {
    List<Reply> findAllByThreadIdOrderByCreatedAtAsc(Long threadId);

    Optional<Reply> findByIdAndThreadId(Long id, Long threadId);

    Optional<Reply> findByIdAndThreadIdAndUserId(Long id, Long threadId, Long userId);
}
