package com.shrishrimalgroup.journalApp.controller;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.LoginRequest;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.entity.UserContact;
import com.shrishrimalgroup.journalApp.service.DoctorService;
import com.shrishrimalgroup.journalApp.service.FeedbackService;
import com.shrishrimalgroup.journalApp.service.UserDetailsServiceImpl;
import com.shrishrimalgroup.journalApp.service.UserService;
import com.shrishrimalgroup.journalApp.utilis.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@Slf4j

@RequestMapping("/public")
public class PublicController {
    @Autowired
    private UserService userService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/health-check")
    public String healthCheck() {
        return "OK";
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/signup")
    public void signup(@RequestBody User user) {
        userService.saveNewEntry(user); // This encrypts passwords properly
    }

    @PostMapping("/signup/doctor")
    public void signupDoc(@RequestBody Doctor doctor){
        doctorService.saveNewEntry(doctor);
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUserNameOrEmail(), loginRequest.getPassword())
            );
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUserNameOrEmail());
            String jwt = jwtUtil.generateToken(userDetails.getUsername());
            return ResponseEntity.ok(Map.of(
                    "token", jwt,
                    "username", userDetails.getUsername(),
                    "roles",userDetails.getAuthorities()
            ));
        } catch (Exception e) {
            log.error("Error during login: ", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }



    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/feedback")
    public ResponseEntity<?> feedback(@RequestBody UserContact userContact){
        try{
            feedbackService.saveNewEntry(userContact);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback Excepted");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Feedback not Excepted");
        }
    }






}
