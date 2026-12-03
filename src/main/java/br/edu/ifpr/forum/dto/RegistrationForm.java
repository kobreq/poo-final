package br.edu.ifpr.forum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Informe um nome de usuário.")
    @Size(min = 3, max = 40, message = "Use entre 3 e 40 caracteres.")
    private String username;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Digite um e-mail válido.")
    private String email;

    @NotBlank(message = "Informe uma senha.")
    @Size(min = 6, max = 72, message = "A senha deve ter pelo menos 6 caracteres.")
    private String password;

    @NotBlank(message = "Confirme sua senha.")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
