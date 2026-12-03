package br.edu.ifpr.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReplyForm {

    @NotBlank(message = "Escreva uma resposta.")
    @Size(max = 2000, message = "A resposta pode ter no máximo 2000 caracteres.")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
