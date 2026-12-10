package br.edu.ifpr.forum.controller;

import br.edu.ifpr.forum.dto.ReplyForm;
import br.edu.ifpr.forum.dto.ReplyResponse;
import br.edu.ifpr.forum.dto.ThreadForm;
import br.edu.ifpr.forum.dto.ThreadResponse;
import br.edu.ifpr.forum.model.Reply;
import br.edu.ifpr.forum.model.Thread;
import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.service.AnonymousNumberService;
import br.edu.ifpr.forum.service.ReplyService;
import br.edu.ifpr.forum.service.ThreadService;
import br.edu.ifpr.forum.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/threads")
public class ThreadController {

    private final ThreadService threadService;
    private final ReplyService replyService;
    private final UserService userService;
    private final AnonymousNumberService anonymousNumberService;

    public ThreadController(ThreadService threadService, ReplyService replyService,
                            UserService userService, AnonymousNumberService anonymousNumberService) {
        this.threadService = threadService;
        this.replyService = replyService;
        this.userService = userService;
        this.anonymousNumberService = anonymousNumberService;
    }

    @GetMapping
    public List<ThreadResponse> list(@RequestParam(required = false) String categoria,
                                     @RequestParam(required = false) String busca) {
        return threadService.findAll(categoria, busca).stream().map(ThreadResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ThreadResponse detail(@PathVariable Long id) {
        return ThreadResponse.from(threadService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ThreadResponse> create(@Valid @RequestBody ThreadForm form,
                                                 Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        Thread thread = threadService.create(form.getTitle(), form.getContent(), form.getCategoryId(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ThreadResponse.from(thread));
    }

    @PutMapping("/{id}")
    public ThreadResponse edit(@PathVariable Long id, @Valid @RequestBody ThreadForm form,
                               Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        requireOwner(id, user);
        threadService.update(id, form.getTitle(), form.getContent(), form.getCategoryId(), user);
        return ThreadResponse.from(threadService.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        requireOwner(id, user);
        threadService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/replies")
    public List<ReplyResponse> replies(@PathVariable Long id) {
        threadService.findById(id);
        return replyService.findByThread(id).stream().map(ReplyResponse::from).toList();
    }

    @PostMapping("/{id}/replies")
    public ResponseEntity<ReplyResponse> reply(@PathVariable Long id, @Valid @RequestBody ReplyForm form,
                                               Authentication authentication, HttpSession session) {
        User user = null;
        Integer anonymousNumber = null;
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            user = userService.findByLogin(authentication.getName());
        } else {
            anonymousNumber = anonymousNumberService.getNumber(session);
        }

        var reply = replyService.create(id, form.getContent(), user, anonymousNumber);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReplyResponse.from(reply));
    }

    @PutMapping("/{threadId}/replies/{replyId}")
    public ReplyResponse editReply(@PathVariable Long threadId, @PathVariable Long replyId,
                                   @Valid @RequestBody ReplyForm form, Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        requireReplyOwner(threadId, replyId, user);
        return ReplyResponse.from(replyService.update(threadId, replyId, form.getContent(), user));
    }

    @DeleteMapping("/{threadId}/replies/{replyId}")
    public ResponseEntity<Void> deleteReply(@PathVariable Long threadId, @PathVariable Long replyId,
                                            Authentication authentication) {
        User user = userService.findByLogin(authentication.getName());
        requireReplyOwner(threadId, replyId, user);
        replyService.delete(threadId, replyId, user);
        return ResponseEntity.noContent().build();
    }

    private void requireOwner(Long id, User user) {
        Thread thread = threadService.findById(id);
        if (!thread.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você só pode alterar suas próprias discussões.");
        }
    }

    private void requireReplyOwner(Long threadId, Long replyId, User user) {
        Reply reply = replyService.findById(threadId, replyId);
        if (reply.getUser() == null || !reply.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você só pode alterar ou apagar suas próprias respostas.");
        }
    }
}
