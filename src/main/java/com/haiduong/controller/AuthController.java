package com.haiduong.controller;

import com.haiduong.config.AdminInitializer;
import com.haiduong.dto.ChangePasswordForm;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.FeedbackRepository;
import com.haiduong.service.AccountService;
import com.haiduong.service.DistrictService;
import com.haiduong.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Đăng nhập và trang quản trị. */
@Controller
public class AuthController {

    private final AccountService accountService;
    private final SchoolService schoolService;
    private final DistrictService districtService;
    private final FeedbackRepository feedbackRepository;

    public AuthController(AccountService accountService, SchoolService schoolService,
                          DistrictService districtService, FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
        this.accountService = accountService;
        this.schoolService = schoolService;
        this.districtService = districtService;
    }

    @GetMapping("/dang-nhap")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/admin";
        }
        return "login";
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("active", "admin");
        model.addAttribute("thptCount", schoolService.countByLevel(SchoolLevel.THPT));
        model.addAttribute("thcsCount", schoolService.countByLevel(SchoolLevel.THCS));
        model.addAttribute("thCount", schoolService.countByLevel(SchoolLevel.TIEU_HOC));
        model.addAttribute("communeTotal", districtService.countCommunes());
        model.addAttribute("newFeedback", feedbackRepository.countByHandledFalse());
        return "admin/dashboard";
    }

    @GetMapping("/admin/doi-mat-khau")
    public String changePasswordForm(Model model, Authentication auth) {
        model.addAttribute("active", "admin");
        model.addAttribute("mustChange", accountService.mustChangePassword(auth.getName()));
        model.addAttribute("form", new ChangePasswordForm());
        return "admin/change-password";
    }

    @PostMapping("/admin/doi-mat-khau")
    public String changePassword(@Valid @ModelAttribute("form") ChangePasswordForm form, BindingResult result,
                                 Authentication auth, Model model, RedirectAttributes redirect) {
        model.addAttribute("active", "admin");
        model.addAttribute("mustChange", accountService.mustChangePassword(auth.getName()));
        if (AdminInitializer.DEFAULT_PASSWORD.equals(form.getNewPassword())) {
            result.rejectValue("newPassword", "default", "Không được dùng lại mật khẩu mặc định");
        } else if (form.getNewPassword() != null && form.getNewPassword().equals(form.getCurrentPassword())) {
            result.rejectValue("newPassword", "same", "Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        if (result.hasErrors()) {
            return "admin/change-password";
        }
        if (!accountService.changePassword(auth.getName(), form.getCurrentPassword(), form.getNewPassword())) {
            result.rejectValue("currentPassword", "wrong", "Mật khẩu hiện tại không đúng");
            return "admin/change-password";
        }
        redirect.addFlashAttribute("message", "Đã đổi mật khẩu thành công.");
        return "redirect:/admin";
    }
}
