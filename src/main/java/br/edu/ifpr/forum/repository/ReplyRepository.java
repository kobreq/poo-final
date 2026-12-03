package br.edu.ifpr.forum.repository;

import br.edu.ifpr.forum.model.Reply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReplyRepository extends JpaRepository<Reply, Long> {
    List<Reply> findAllByThreadIdOrderByCreatedAtAsc(Long threadId);
}
