package com.shrishrimalgroup.journalApp.config;

import java.security.SecureRandom;

public class OTPGenerator {
    private static final String DIGITS = "0123456789";
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom random = new SecureRandom();

    // Generate numeric OTP (only digits)
    public static String generateNumericOTP(int length) {
        StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        return otp.toString();
    }

    // Generate alphanumeric OTP
    public static String generateAlphaNumericOTP(int length) {
        StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
        }
        return otp.toString();
    }

    public static void main(String[] args) {
        System.out.println("6-digit Numeric OTP: " + generateNumericOTP(6));
        System.out.println("8-char Alphanumeric OTP: " + generateAlphaNumericOTP(8));
    }
}
