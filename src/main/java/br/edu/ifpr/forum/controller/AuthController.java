package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.dto.RegistrationForm;
import br.edu.ifpr.forum.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationForm registrationForm,
                           BindingResult result) {
        if (!Objects.equals(registrationForm.getPassword(), registrationForm.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "As senhas não são iguais.");
        }
        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.register(registrationForm.getUsername(), registrationForm.getEmail(),
                    registrationForm.getPassword());
        } catch (IllegalArgumentException exception) {
            result.reject("account.exists", exception.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
