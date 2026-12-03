package br.edu.ifpr.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ThreadForm {

    @NotBlank(message = "Escreva um título.")
    @Size(max = 120, message = "O título pode ter no máximo 120 caracteres.")
    private String title;

    @NotBlank(message = "Escreva o conteúdo da discussão.")
    @Size(max = 5000, message = "O conteúdo pode ter no máximo 5000 caracteres.")
    private String content;

    @NotNull(message = "Escolha uma categoria.")
    private Long categoryId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
