package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void saveEntry(User user) {
        userRepository.save(user);
    }

    @Transactional
    public boolean saveNewEntry(User user) {
        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setRoles(Arrays.asList("USER"));
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            log.error("Error saving new user: {}", user.getUserName(), e);
            return false;
        }
    }

    public boolean changePassword(User user, String newPassword) {
        if (user == null || newPassword == null || newPassword.isEmpty()) return false;
        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            log.error("Failed to change password for user {}", user.getUserName(), e);
            return false;
        }
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public User findByUserName(String username) {
        return userRepository.findByUserName(username);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public void deleteById(ObjectId id) {
        userRepository.deleteById(id);
    }

    public void saveAdmin(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Arrays.asList("USER", "ADMIN"));
        userRepository.save(user);
    }

    public User findById(ObjectId id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    // Helper method for login: find by username OR email
    public User findByUsernameOrEmail(String usernameOrEmail) {
        User user = findByEmail(usernameOrEmail);
        if (user == null) {
            user = findByUserName(usernameOrEmail);
        }
        return user;
    }

    public List<ObjectId> getAllUserIds() {
        return userRepository.findAll()
                .stream()
                .map(User::getId)
                .toList();
    }
}

