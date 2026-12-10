package br.edu.ifpr.forum.repository;

import br.edu.ifpr.forum.model.Thread;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ThreadRepository extends JpaRepository<Thread, Long> {
    List<Thread> findAllByOrderByCreatedAtDesc();

    List<Thread> findAllByCategorySlugOrderByCreatedAtDesc(String slug);

    @Query("""
            select t from Thread t
            where (:categorySlug is null or t.category.slug = :categorySlug)
              and (lower(t.title) like lower(concat('%', :searchTerm, '%'))
                   or lower(t.content) like lower(concat('%', :searchTerm, '%')))
            order by t.createdAt desc
            """)
    List<Thread> search(@Param("categorySlug") String categorySlug, @Param("searchTerm") String searchTerm);

    Optional<Thread> findByIdAndUserId(Long id, Long userId);

    List<Thread> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
