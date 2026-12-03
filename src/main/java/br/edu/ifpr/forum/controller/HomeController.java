package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.service.CategoryService;
import br.edu.ifpr.forum.service.ThreadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ThreadService threadService;
    private final CategoryService categoryService;

    public HomeController(ThreadService threadService, CategoryService categoryService) {
        this.threadService = threadService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String categoria, Model model) {
        model.addAttribute("threads", threadService.findAll(categoria));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategory", categoria);
        return "index";
    }
}
