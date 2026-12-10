package com.haiduong.service;

import com.haiduong.model.AppUser;
import com.haiduong.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Đăng nhập (UserDetailsService) và quản lý mật khẩu tài khoản quản trị. */
@Service
public class AccountService implements UserDetailsService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .disabled(!u.isEnabled())
                .build();
    }

    /**
     * Đổi mật khẩu.
     *
     * @return false nếu mật khẩu hiện tại không đúng
     */
    @Transactional
    public boolean changePassword(String username, String currentPassword, String newPassword) {
        AppUser u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
        if (!passwordEncoder.matches(currentPassword, u.getPasswordHash())) {
            return false;
        }
        u.changePassword(passwordEncoder.encode(newPassword));
        return true;
    }

    /** Tài khoản có đang bị yêu cầu đổi mật khẩu không. */
    @Transactional(readOnly = true)
    public boolean mustChangePassword(String username) {
        return userRepository.findByUsername(username).map(AppUser::isMustChangePassword).orElse(false);
    }
}
