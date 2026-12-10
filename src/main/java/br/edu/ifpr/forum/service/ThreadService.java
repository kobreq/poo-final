package br.edu.ifpr.forum.service;

import br.edu.ifpr.forum.model.Category;
import br.edu.ifpr.forum.model.Thread;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.repository.CategoryRepository;
import br.edu.ifpr.forum.repository.ThreadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ThreadService {

    private final ThreadRepository threadRepository;
    private final CategoryRepository categoryRepository;

    public ThreadService(ThreadRepository threadRepository, CategoryRepository categoryRepository) {
        this.threadRepository = threadRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Thread> findAll(String categorySlug, String searchTerm) {
        String category = categorySlug == null || categorySlug.isBlank() ? null : categorySlug.trim();
        String search = searchTerm == null || searchTerm.isBlank() ? null : searchTerm.trim();
        if (search != null) {
            return threadRepository.search(category, search);
        }
        if (category == null) {
            return threadRepository.findAllByOrderByCreatedAtDesc();
        }
        return threadRepository.findAllByCategorySlugOrderByCreatedAtDesc(category);
    }

    public Thread findById(Long id) {
        return threadRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discussão não encontrada."));
    }

    @Transactional
    public Thread create(String title, String content, Long categoryId, User user) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Escolha uma categoria válida."));
        return threadRepository.save(new Thread(title.trim(), content.trim(), user, category));
    }

    @Transactional
    public void update(Long id, String title, String content, Long categoryId, User user) {
        Thread thread = findOwnedThread(id, user);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Escolha uma categoria válida."));
        thread.updateContent(title.trim(), content.trim(), category);
        threadRepository.save(thread);
    }

    @Transactional
    public void delete(Long id, User user) {
        threadRepository.delete(findOwnedThread(id, user));
    }

    public List<Thread> findByUser(User user) {
        return threadRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId());
    }

    private Thread findOwnedThread(Long id, User user) {
        return threadRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Você só pode alterar suas próprias discussões."));
    }
}
