package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.dto.ReplyForm;
import br.edu.ifpr.forum.dto.ThreadForm;
import br.edu.ifpr.forum.model.Thread;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.service.AnonymousNumberService;
import br.edu.ifpr.forum.service.CategoryService;
import br.edu.ifpr.forum.service.ReplyService;
import br.edu.ifpr.forum.service.ThreadService;
import br.edu.ifpr.forum.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/threads")
public class ThreadController {

    private final ThreadService threadService;
    private final ReplyService replyService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final AnonymousNumberService anonymousNumberService;

    public ThreadController(ThreadService threadService, ReplyService replyService,
                            CategoryService categoryService, UserService userService,
                            AnonymousNumberService anonymousNumberService) {
        this.threadService = threadService;
        this.replyService = replyService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.anonymousNumberService = anonymousNumberService;
    }

    @GetMapping("/new")
    public String newThread(Model model) {
        model.addAttribute("threadForm", new ThreadForm());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Nova discussão");
        return "thread-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute ThreadForm threadForm, BindingResult result,
                         Authentication authentication, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Nova discussão");
            return "thread-form";
        }
        Thread thread = threadService.create(threadForm.getTitle(), threadForm.getContent(),
                threadForm.getCategoryId(), userService.findByLogin(authentication.getName()));
        return "redirect:/threads/" + thread.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Thread thread = threadService.findById(id);
        model.addAttribute("thread", thread);
        model.addAttribute("replies", replyService.findByThread(id));
        model.addAttribute("replyForm", new ReplyForm());
        return "thread-detail";
    }

    @PostMapping("/{id}/replies")
    public String reply(@PathVariable Long id, @Valid @ModelAttribute ReplyForm replyForm,
                        BindingResult result, Authentication authentication, HttpSession session,
                        Model model) {
        if (result.hasErrors()) {
            Thread thread = threadService.findById(id);
            model.addAttribute("thread", thread);
            model.addAttribute("replies", replyService.findByThread(id));
            return "thread-detail";
        }

        User user = null;
        Integer anonymousNumber = null;
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            user = userService.findByLogin(authentication.getName());
        } else {
            anonymousNumber = anonymousNumberService.getNumber(session);
        }
        replyService.create(id, replyForm.getContent(), user, anonymousNumber);
        return "redirect:/threads/" + id + "#respostas";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Authentication authentication, Model model) {
        Thread thread = findOwnedThread(id, authentication);
        ThreadForm form = new ThreadForm();
        form.setTitle(thread.getTitle());
        form.setContent(thread.getContent());
        form.setCategoryId(thread.getCategory().getId());
        model.addAttribute("threadForm", form);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Editar discussão");
        model.addAttribute("threadId", id);
        return "thread-form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute ThreadForm threadForm,
                       BindingResult result, Authentication authentication, Model model) {
        findOwnedThread(id, authentication);
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Editar discussão");
            model.addAttribute("threadId", id);
            return "thread-form";
        }
        threadService.update(id, threadForm.getTitle(), threadForm.getContent(),
                threadForm.getCategoryId(), userService.findByLogin(authentication.getName()));
        return "redirect:/threads/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        threadService.delete(id, user);
        return "redirect:/";
    }

    private Thread findOwnedThread(Long id, Authentication authentication) {
        Thread thread = threadService.findById(id);
        User user = userService.findByLogin(authentication.getName());
        if (!thread.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode alterar esta discussão.");
        }
        return thread;
    }
}
