package com.pos.config;

import com.pos.service.UserDetailsServiceImpl;
import com.pos.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final int MAX_ATTEMPTS = 5;

    private final UserDetailsServiceImpl userDetailsService;
    private final UserRepository userRepository;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService, UserRepository userRepository) {
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authProvider())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .successHandler(loginSuccessHandler())
                .failureHandler(loginFailureHandler())
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .addLogoutHandler(logoutAuditHandler())
                .logoutSuccessHandler((request, response, authentication) -> {
                    request.getSession().setAttribute("loginSuccess", "You have been logged out successfully.");
                    response.sendRedirect("/login");
                })
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication auth) -> {
            String ip = request.getRemoteAddr();
            userDetailsService.onLoginSuccess(auth.getName(), ip);
            response.sendRedirect("/dashboard");
        };
    }

    @Bean
    public AuthenticationFailureHandler loginFailureHandler() {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException ex) -> {
            String username = request.getParameter("username");
            String ip = request.getRemoteAddr();

            if (ex instanceof LockedException) {
                request.getSession().setAttribute("loginError", "Your account has been locked due to 5 consecutive failed login attempts. Please contact the administrator.");
                response.sendRedirect("/login");
                return;
            }

            userDetailsService.onLoginFailure(username, ip);

            userRepository.findByUsername(username).ifPresentOrElse(user -> {
                try {
                    if (user.isLocked()) {
                        request.getSession().setAttribute("loginError", "Your account has been locked due to 5 consecutive failed login attempts. Please contact the administrator.");
                    } else if (user.getRole().name().equals("ADMIN")) {
                        request.getSession().setAttribute("loginError", "Invalid username or password.");
                    } else {
                        int remaining = MAX_ATTEMPTS - user.getFailedAttempts();
                        request.getSession().setAttribute("loginError", "Invalid username or password. " + remaining + " attempt(s) remaining before your account is locked.");
                    }
                    response.sendRedirect("/login");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, () -> {
                try {
                    request.getSession().setAttribute("loginError", "Invalid username or password.");
                    response.sendRedirect("/login");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        };
    }

    @Bean
    public org.springframework.security.web.authentication.logout.LogoutHandler logoutAuditHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication auth) -> {
            if (auth != null) {
                userDetailsService.onLogout(auth.getName(), request.getRemoteAddr());
            }
        };
    }
}
