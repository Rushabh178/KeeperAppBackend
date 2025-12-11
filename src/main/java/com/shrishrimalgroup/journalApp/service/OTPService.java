package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.config.OTPGenerator;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class OTPService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    private final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

    public OTPService() {
        scheduler.initialize();
    }

    public String generateAndSendOtp(User user, String subject) {
        String otp = OTPGenerator.generateAlphaNumericOTP(6);
        user.setOtp(otp);
        userRepository.save(user);

        emailService.sendOTP(user.getEmail(), subject, "Your OTP is: " + otp + "\n(It will expire in 1 minute)");

        scheduler.schedule(() -> {
            User u = userRepository.findById(user.getId()).orElse(null);
            if (u != null && otp.equals(u.getOtp())) {
                u.setOtp(null);
                userRepository.save(u);
                log.info("OTP expired and cleared for user: {}", u.getEmail());
            }
        }, java.util.Date.from(java.time.Instant.now().plus(Duration.ofMinutes(5))));

        return otp;
    }

    public boolean validateOtp(User user, String otp) {
        return otp.equals(user.getOtp());
    }
}
