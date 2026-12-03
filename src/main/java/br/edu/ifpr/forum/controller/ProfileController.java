package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.service.ThreadService;
import br.edu.ifpr.forum.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
public class ProfileController {

    private final UserService userService;
    private final ThreadService threadService;

    public ProfileController(UserService userService, ThreadService threadService) {
        this.userService = userService;
        this.threadService = threadService;
    }

    @GetMapping("/{username}")
    public String profile(@PathVariable String username, Model model) {
        var user = userService.findByUsername(username);
        model.addAttribute("profile", user);
        model.addAttribute("threads", threadService.findByUser(user));
        return "profile";
    }
}
