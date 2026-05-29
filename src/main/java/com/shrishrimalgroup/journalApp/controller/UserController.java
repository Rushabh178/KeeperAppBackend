package com.shrishrimalgroup.journalApp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shrishrimalgroup.journalApp.api.response.WeatherResponse;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import com.shrishrimalgroup.journalApp.service.UserService;
import com.shrishrimalgroup.journalApp.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private WeatherService weatherService;



    // Get all users
    @GetMapping("/all")
    public List<User> getAllUsers() {
        return userService.getAll();
    }

    // Get logged-in user
    @GetMapping("/profile")
    public ResponseEntity<?> getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateUser(
            @RequestParam("user") String userJson,
            @RequestParam(value = "profilePhotoUrl", required = false) String profilePhotoUrl
    ) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User existingUser = userService.findByUserName(userName);

            if (existingUser == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            ObjectMapper objectMapper = new ObjectMapper();
            User updatedUser = objectMapper.readValue(userJson, User.class);
            existingUser.setUserName(updatedUser.getUserName());
            existingUser.setFirstName(updatedUser.getFirstName());
            existingUser.setLastName(updatedUser.getLastName());
            existingUser.setEmail(updatedUser.getEmail());
            existingUser.setMobile(updatedUser.getMobile());
            existingUser.setCountry(updatedUser.getCountry());
            existingUser.setState(updatedUser.getState());
            existingUser.setSentimentAnalysis(updatedUser.isSentimentAnalysis());

            if (updatedUser.getPassword() != null
                    && !updatedUser.getPassword().isEmpty()
                    && !updatedUser.getPassword().equals(existingUser.getPassword())) {
                existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }

            if (profilePhotoUrl != null && !profilePhotoUrl.isEmpty()) {
                existingUser.setProfilePhotoUrl(profilePhotoUrl);
            } else if (updatedUser.getProfilePhotoUrl() != null && !updatedUser.getProfilePhotoUrl().isEmpty()) {
                existingUser.setProfilePhotoUrl(updatedUser.getProfilePhotoUrl());
            }

            userService.saveNewEntry(existingUser);
            return ResponseEntity.ok(existingUser);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Profile update failed");
        }
    }



    // Delete user account
    @DeleteMapping
    public ResponseEntity<?> deleteUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User userInDB = userService.findByUserName(userName);
        if (userInDB != null) {
            userRepository.delete(userInDB);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/id")
    public ResponseEntity<?> deleteUserById() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        userRepository.deleteByUserName(authentication.getName());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    public ResponseEntity<?> greeting() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        WeatherResponse weatherResponse = weatherService.getWeather("Mumbai");
        String greeting = "";
        if (weatherResponse != null) {
            greeting = ", Weather feels like " + weatherResponse.getCurrent().getFeelslike();
        }
        return new ResponseEntity<>("Hi " + authentication.getName() + greeting + "°C", HttpStatus.OK);
    }
}
