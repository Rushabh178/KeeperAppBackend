package com.shrishrimalgroup.journalApp.utilis;

import java.util.concurrent.ConcurrentHashMap;

public class SignupOtpStore {

    private static final ConcurrentHashMap<String, String> otpMap = new ConcurrentHashMap<>();

    public static void store(String email, String otp) {
        otpMap.put(email, otp);
    }

    public static boolean verify(String email, String otp) {
        return otp.equals(otpMap.get(email));
    }

    public static void remove(String email) {
        otpMap.remove(email);
    }
}
