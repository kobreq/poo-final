package br.edu.ifpr.forum.dto;

import br.edu.ifpr.forum.model.User;

import java.time.LocalDateTime;

public record UserResponse(Long id, String username, LocalDateTime createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getCreatedAt());
    }
}
