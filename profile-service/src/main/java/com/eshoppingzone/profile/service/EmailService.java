package com.eshoppingzone.profile.service;

public interface EmailService {
    void sendPasswordResetEmail(String toEmail, String recipientName, String otp);
}
