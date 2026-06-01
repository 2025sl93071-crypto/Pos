package com.pos.service;

import com.pos.entity.AuditLog;
import com.pos.entity.User;
import com.pos.repository.AuditLogRepository;
import com.pos.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepo;
    private final AuditLogRepository auditRepo;

    public UserDetailsServiceImpl(UserRepository userRepo, AuditLogRepository auditRepo) {
        this.userRepo = userRepo;
        this.auditRepo = auditRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .accountLocked(user.isLocked())
                .disabled(!user.isEnabled())
                .build();
    }

    public void onLoginSuccess(String username, String ip) {
        userRepo.findByUsername(username).ifPresent(u -> {
            u.setFailedAttempts(0);
            userRepo.save(u);
        });
        auditRepo.save(new AuditLog(username, AuditLog.Action.LOGIN_SUCCESS, ip));
    }

    public void onLoginFailure(String username, String ip) {
        auditRepo.save(new AuditLog(username, AuditLog.Action.LOGIN_FAILED, ip));
        userRepo.findByUsername(username).ifPresent(u -> {
            if (u.getRole() == User.Role.ADMIN) return; // admin account is never locked
            int attempts = u.getFailedAttempts() + 1;
            u.setFailedAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                u.setLocked(true);
                u.setLockedAt(LocalDateTime.now());
                auditRepo.save(new AuditLog(username, AuditLog.Action.ACCOUNT_LOCKED, ip));
            }
            userRepo.save(u);
        });
    }

    public void onLogout(String username, String ip) {
        auditRepo.save(new AuditLog(username, AuditLog.Action.LOGOUT, ip));
    }
}
