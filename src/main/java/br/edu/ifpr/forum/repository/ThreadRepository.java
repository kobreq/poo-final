package br.edu.ifpr.forum.repository;

import br.edu.ifpr.forum.model.Thread;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ThreadRepository extends JpaRepository<Thread, Long> {
    List<Thread> findAllByOrderByCreatedAtDesc();

    List<Thread> findAllByCategorySlugOrderByCreatedAtDesc(String slug);

    Optional<Thread> findByIdAndUserId(Long id, Long userId);

    List<Thread> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
