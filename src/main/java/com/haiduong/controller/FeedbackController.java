package com.haiduong.controller;

import com.haiduong.dto.FeedbackForm;
import com.haiduong.model.Feedback;
import com.haiduong.repository.FeedbackRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Form góp ý / báo sai sót cho người xem. */
@Controller
public class FeedbackController {

    /** Mỗi địa chỉ IP gửi tối đa 5 góp ý trong 10 phút (chống spam). */
    static final int LIMIT = 5;
    static final Duration WINDOW = Duration.ofMinutes(10);

    private final FeedbackRepository repository;
    private final Map<String, Deque<Instant>> recent = new ConcurrentHashMap<>();

    public FeedbackController(FeedbackRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/gop-y")
    public String form(@RequestParam(name = "trang", required = false) String page, Model model) {
        if (!model.containsAttribute("form")) {
            FeedbackForm form = new FeedbackForm();
            form.setPageUrl(safePath(page));
            model.addAttribute("form", form);
        }
        model.addAttribute("pageDescription", "Gửi góp ý, báo sai sót số liệu cho website giới thiệu Hải Dương.");
        return "feedback";
    }

    @PostMapping("/gop-y")
    public String submit(@Valid @ModelAttribute("form") FeedbackForm form, BindingResult result,
                         HttpServletRequest request, Model model, RedirectAttributes redirect) {
        // Bot điền ô ẩn: giả vờ thành công, không lưu.
        if (form.getWebsite() != null && !form.getWebsite().isBlank()) {
            redirect.addFlashAttribute("sent", true);
            return "redirect:/gop-y";
        }
        if (result.hasErrors()) {
            return "feedback";
        }
        if (!allow(request.getRemoteAddr())) {
            model.addAttribute("tooMany", true);
            return "feedback";
        }
        repository.save(new Feedback(trim(form.getName()), trim(form.getContact()), safePath(form.getPageUrl()),
                form.getMessage().trim()));
        redirect.addFlashAttribute("sent", true);
        return "redirect:/gop-y";
    }

    private boolean allow(String ip) {
        Instant now = Instant.now();
        Deque<Instant> times = recent.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (times) {
            while (!times.isEmpty() && times.peekFirst().isBefore(now.minus(WINDOW))) {
                times.pollFirst();
            }
            if (times.size() >= LIMIT) {
                return false;
            }
            times.addLast(now);
        }
        if (recent.size() > 10_000) {
            recent.clear();
        }
        return true;
    }

    /** Chỉ nhận đường dẫn nội bộ ("/du-lich/1"), bỏ link ngoài để tránh chèn liên kết lạ. */
    static String safePath(String path) {
        if (path == null) {
            return null;
        }
        String p = path.trim();
        if (!p.startsWith("/") || p.startsWith("//") || p.contains("\\") || p.length() > 300) {
            return null;
        }
        return p;
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
