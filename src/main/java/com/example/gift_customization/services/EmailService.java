package com.example.gift_customization.services;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender javaMailSender;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    // Send registration email
    public void sendRegistrationEmail(String recipientEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipientEmail);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send registration email", e);
        }
    }

    // Send payment email with HTML formatting and delivery code
    public void sendPaymentEmail(String recipientEmail, String productName, String productPrice, Long orderId, String deliveryCode) {
        try {
            String subject = "Your Customized Gift Payment Details";
            String htmlContent = String.format(
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px;'>" +
                "<h2 style='color: #5c6bc0; text-align: center;'>🎁 Your Customized Gift Order Details</h2>" +
                "<div style='background: #f8f9fa; padding: 20px; border-radius: 8px; margin: 20px 0;'>" +
                "<p><strong>🛍️ Product:</strong> %s</p>" +
                "<p><strong>💰 Price:</strong> %s</p>" +
                "<p><strong>📦 Order ID:</strong> %d</p>" +
                "<p><strong>🎫 Delivery Code:</strong> <span style='font-size: 24px; color: #5c6bc0; font-weight: bold; letter-spacing: 2px;'>%s</span></p>" +
                "</div>" +
                "<div style='background: #e8f5e9; padding: 15px; border-radius: 8px; margin-top: 20px;'>" +
                "<p style='color: #2e7d32; margin: 0;'>⚠️ Important: Please save your delivery code. You'll need it to collect your order.</p>" +
                "</div>" +
                "<p style='text-align: center; color: #666; margin-top: 20px;'>Thank you for choosing our customization service! 🙏</p>" +
                "</div>",
                productName, productPrice, orderId, deliveryCode
            );

            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true indicates HTML content
            
            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send payment email", e);
        }
    }
} 