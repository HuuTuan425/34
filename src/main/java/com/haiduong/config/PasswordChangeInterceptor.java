package com.haiduong.config;

import com.haiduong.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Khi quản trị viên đang dùng mật khẩu mặc định / mật khẩu vừa đặt lại:
 * mọi trang quản trị đều chuyển sang trang Đổi mật khẩu cho tới khi đổi xong.
 */
@Configuration
public class PasswordChangeInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    static final String CHANGE_URL = "/admin/doi-mat-khau";

    private final AccountService accountService;

    public PasswordChangeInterceptor(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this)
                .addPathPatterns("/admin", "/admin/**", "/truong-hoc/them", "/truong-hoc/*/sua", "/truong-hoc/*/xoa")
                .excludePathPatterns(CHANGE_URL);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return true;
        }
        if (accountService.mustChangePassword(auth.getName())) {
            response.sendRedirect(request.getContextPath() + CHANGE_URL);
            return false;
        }
        return true;
    }
}
