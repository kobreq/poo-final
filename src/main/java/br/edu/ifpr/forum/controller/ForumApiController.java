package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.dto.ThreadResponse;
import br.edu.ifpr.forum.dto.UserResponse;
import br.edu.ifpr.forum.model.Category;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.service.CategoryService;
import br.edu.ifpr.forum.service.ThreadService;
import br.edu.ifpr.forum.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ForumApiController {

    private final CategoryService categoryService;
    private final ThreadService threadService;
    private final UserService userService;

    public ForumApiController(CategoryService categoryService, ThreadService threadService, UserService userService) {
        this.categoryService = categoryService;
        this.threadService = threadService;
        this.userService = userService;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Map.of("authenticated", false);
        }
        User user = userService.findByLogin(authentication.getName());
        return Map.of("authenticated", true, "user", UserResponse.from(user));
    }

    @GetMapping("/users/{username}")
    public Map<String, Object> profile(@PathVariable String username) {
        User user = userService.findByUsername(username);
        List<ThreadResponse> threads = threadService.findByUser(user).stream().map(ThreadResponse::from).toList();
        return Map.of("user", UserResponse.from(user), "threads", threads);
    }
}
