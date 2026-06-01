package com.pos.service;

import com.pos.entity.User;
import com.pos.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public List<User> findAll() {
        return userRepo.findAll();
    }

    public User findById(Long id) {
        return userRepo.findById(id).orElseThrow();
    }

    public User findByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow();
    }

    public void createUser(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        userRepo.save(user);
    }

    public void updateProfile(Long id, String fullName, String email, String phone) {
        User user = findById(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        userRepo.save(user);
    }

    public void changePassword(Long id, String newPassword) {
        User user = findById(id);
        user.setPassword(encoder.encode(newPassword));
        userRepo.save(user);
    }

    public void unlockUser(Long id) {
        User user = findById(id);
        user.setLocked(false);
        user.setFailedAttempts(0);
        user.setLockedAt(null);
        userRepo.save(user);
    }

    public void toggleEnabled(Long id) {
        User user = findById(id);
        user.setEnabled(!user.isEnabled());
        userRepo.save(user);
    }
}
