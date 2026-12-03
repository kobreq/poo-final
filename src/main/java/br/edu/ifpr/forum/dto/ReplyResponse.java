package br.edu.ifpr.forum.dto;

import br.edu.ifpr.forum.model.Reply;

import java.time.LocalDateTime;

public record ReplyResponse(Long id, String content, LocalDateTime createdAt, String authorName) {
    public static ReplyResponse from(Reply reply) {
        return new ReplyResponse(reply.getId(), reply.getContent(), reply.getCreatedAt(), reply.getAuthorName());
    }
}
