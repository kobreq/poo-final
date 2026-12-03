package br.edu.ifpr.forum.dto;

import br.edu.ifpr.forum.model.Thread;

import java.time.LocalDateTime;

public record ThreadResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long categoryId,
        String categoryName,
        String categorySlug,
        Long userId,
        String username
) {
    public static ThreadResponse from(Thread thread) {
        return new ThreadResponse(
                thread.getId(),
                thread.getTitle(),
                thread.getContent(),
                thread.getCreatedAt(),
                thread.getUpdatedAt(),
                thread.getCategory().getId(),
                thread.getCategory().getName(),
                thread.getCategory().getSlug(),
                thread.getUser().getId(),
                thread.getUser().getUsername()
        );
    }
}
