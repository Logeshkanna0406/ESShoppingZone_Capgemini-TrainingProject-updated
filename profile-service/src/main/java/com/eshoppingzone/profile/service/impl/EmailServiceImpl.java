package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Autowired(required = false)
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    @Async
    public void sendPasswordResetEmail(String toEmail, String recipientName, String otp) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            log.warn("Cannot send password reset email: recipient email is null or empty");
            return;
        }

        if (mailSender == null || fromEmail == null || fromEmail.trim().isEmpty()) {
            log.info("📧 [Email Service - Demo/Dev Mode] Real SMTP credentials not configured in .env. Reset OTP for {} ({}) is: {}",
                    recipientName != null ? recipientName : "User", toEmail, otp);
            log.info("💡 To enable real email delivery to {}, set MAIL_USERNAME and MAIL_PASSWORD in your .env file.", toEmail);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, "EShoppingZone Security");
            helper.setTo(toEmail);
            helper.setSubject("🔐 EShoppingZone Password Reset Code: " + otp);

            String htmlContent = buildPasswordResetHtml(recipientName, otp);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("✅ Password reset email successfully dispatched to {}", toEmail);
        } catch (Exception e) {
            log.error("❌ Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            log.info("Fallback Reset OTP for {}: {}", toEmail, otp);
        }
    }

    private String buildPasswordResetHtml(String name, String otp) {
        String displayName = name != null && !name.trim().isEmpty() ? name : "Valued Customer";
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='UTF-8'></head>"
                + "<body style='font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, Helvetica, Arial, sans-serif; background-color: #f4f6f8; margin: 0; padding: 30px;'>"
                + "  <div style='max-width: 560px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.08); border: 1px solid #e0e0e0;'>"
                + "    <div style='background-color: #2874f0; padding: 24px; text-align: center; color: #ffffff;'>"
                + "      <h1 style='margin: 0; font-size: 24px; font-weight: 700; letter-spacing: 0.5px;'>🛒 EShoppingZone</h1>"
                + "      <p style='margin: 4px 0 0; font-size: 14px; opacity: 0.9;'>Security & Account Assistance</p>"
                + "    </div>"
                + "    <div style='padding: 30px 24px; color: #333333; line-height: 1.6;'>"
                + "      <h2 style='font-size: 18px; margin-top: 0; color: #111827;'>Password Reset Request</h2>"
                + "      <p>Hello <strong>" + displayName + "</strong>,</p>"
                + "      <p>We received a request to reset the password for your EShoppingZone account. Use the 6-digit verification code below to proceed:</p>"
                + "      <div style='text-align: center; margin: 28px 0;'>"
                + "        <span style='display: inline-block; font-size: 32px; font-weight: 800; letter-spacing: 8px; color: #2874f0; background: #eef4ff; padding: 14px 28px; border-radius: 8px; border: 2px dashed #2874f0; font-family: monospace;'>"
                + otp
                + "        </span>"
                + "      </div>"
                + "      <p style='font-size: 13px; color: #6b7280; margin-top: 20px;'>"
                + "        ⏱️ This code will expire in <strong>15 minutes</strong>. If you did not make this request, please safely ignore this email; your account remains secure."
                + "      </p>"
                + "    </div>"
                + "    <div style='background-color: #f9fafb; padding: 16px 24px; text-align: center; font-size: 12px; color: #9ca3af; border-top: 1px solid #e5e7eb;'>"
                + "      <p style='margin: 0;'>&copy; 2026 EShoppingZone Inc. All rights reserved.</p>"
                + "    </div>"
                + "  </div>"
                + "</body>"
                + "</html>";
    }
}
