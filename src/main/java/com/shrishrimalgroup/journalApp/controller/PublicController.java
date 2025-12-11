package com.shrishrimalgroup.journalApp.controller;

import com.shrishrimalgroup.journalApp.dto.*;
import com.shrishrimalgroup.journalApp.entity.*;
import com.shrishrimalgroup.journalApp.service.*;
import com.shrishrimalgroup.journalApp.utilis.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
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
    private OTPService otpService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @GetMapping("/health-check")
    public String healthCheck() {
        return "OK";
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/signup")
    public void signup(@RequestBody User user) {
        userService.saveNewEntry(user);
    }

    @PostMapping("/signup/doctor")
    public void signupDoc(@RequestBody Doctor doctor){
        doctorService.saveNewEntry(doctor);
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUserNameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUserNameOrEmail());
            String accessToken = jwtUtil.generateToken(userDetails.getUsername());

            User user = userService.findByUsernameOrEmail(userDetails.getUsername());
            if (user == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("User entity not found");
            }

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
            JwtResponse response = new JwtResponse(
                    accessToken,
                    refreshToken.getToken(),
                    userDetails.getUsername()
            );

            return ResponseEntity.ok(response);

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
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback Accepted");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Feedback not Accepted");
        }
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/send-otp")
    public ResponseEntity<?> OTPgenerator(@RequestBody ForgetPasswordDTO forgetPasswordDTO) {
        try {
            String email = forgetPasswordDTO.getEmail();
            User user = userService.findByEmail(email);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            String subject = "Verify your Account";
            otpService.generateAndSendOtp(user, subject);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "OTP sent successfully to " + email
            ));
        } catch (Exception e) {
            log.error("Error while generating OTP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while generating OTP");
        }
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/otp-verify")
    public ResponseEntity<?> VerifyOtp(@RequestBody VerifyDTO verifyDTO) {
        try {
            String otp = verifyDTO.getOtp();
            String email = verifyDTO.getEmail();

            User user = userService.findByEmail(email);
            boolean isVerified = otpService.validateOtp(user, otp);

            if (isVerified) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "OTP Verified Successfully"
                ));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(Map.of(
                        "success", false,
                        "message", "Incorrect OTP"
                ));
            }
        } catch (Exception e) {
            log.error("Error while verifying OTP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Error while verifying OTP"
            ));
        }
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/change-password")
    public ResponseEntity<?> ChangePassword(@RequestBody NewPasswordDTO newPasswordDTO){
        try {
            User user = userService.findByEmail(newPasswordDTO.getEmail());
            boolean changeFlag = userService.changePassword(user, newPasswordDTO.getNewPassword());
            if(changeFlag){
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Password successfully changed for " + newPasswordDTO.getEmail()
                ));
            }else{
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "message", "Password didn't change for " + newPasswordDTO.getEmail()
                ));
            }

        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while changing Password");
        }
    }

    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequest request) {
        String requestToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String newAccessToken = jwtUtil.generateToken(user.getEmail());

                    refreshTokenService.deleteByUserId(user.getId());
                    RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());

                    JwtResponse resp = new JwtResponse(newAccessToken, newRefreshToken.getToken(), user.getEmail());
                    return ResponseEntity.ok(resp);
                })
                .orElseThrow(() -> new RuntimeException("Refresh token not found in database!"));
    }
}
