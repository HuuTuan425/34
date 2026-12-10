package com.haiduong.controller.admin;

import com.haiduong.repository.FeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản trị: xem và xử lý góp ý của người xem. */
@Controller
@RequestMapping("/admin/gop-y")
public class FeedbackAdminController {

    private final FeedbackRepository repository;

    public FeedbackAdminController(FeedbackRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", repository.findAllByOrderByHandledAscCreatedAtDesc());
        return "admin/feedback-list";
    }

    @PostMapping("/{id}/xong")
    @Transactional
    public String toggle(@PathVariable Long id) {
        repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).toggleHandled();
        return "redirect:/admin/gop-y";
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        repository.deleteById(id);
        redirect.addFlashAttribute("message", "Đã xoá góp ý.");
        return "redirect:/admin/gop-y";
    }
}
