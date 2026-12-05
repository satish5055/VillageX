package com.villagex.service;

import com.villagex.util.ConfigUtil;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * SMTP email integration wrapper. Reports honestly when SMTP credentials are not configured.
 */
public class EmailService {

    public record SendResult(boolean sent, boolean configured, String message) {
    }

    public boolean isConfigured() {
        String host = ConfigUtil.get("VILLAGEX_SMTP_HOST");
        String user = ConfigUtil.get("VILLAGEX_SMTP_USER");
        String pass = ConfigUtil.get("VILLAGEX_SMTP_PASSWORD");
        return host != null && !host.isBlank()
                && user != null && !user.isBlank()
                && pass != null && !pass.isBlank();
    }

    public SendResult sendEmail(String toAddress, String subject, String bodyText) {
        if (!isConfigured()) {
            return new SendResult(
                    false,
                    false,
                    "SMTP email service is not configured. Set VILLAGEX_SMTP_HOST, VILLAGEX_SMTP_USER, and VILLAGEX_SMTP_PASSWORD."
            );
        }

        String host = ConfigUtil.get("VILLAGEX_SMTP_HOST");
        int port = ConfigUtil.getInt("VILLAGEX_SMTP_PORT", 587);
        String user = ConfigUtil.get("VILLAGEX_SMTP_USER");
        String pass = ConfigUtil.get("VILLAGEX_SMTP_PASSWORD");
        String from = ConfigUtil.get("VILLAGEX_MAIL_FROM", user);
        boolean startTls = ConfigUtil.getBoolean("VILLAGEX_SMTP_STARTTLS", true);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", String.valueOf(startTls));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toAddress));
            message.setSubject(subject);
            message.setText(bodyText);
            Transport.send(message);
            return new SendResult(true, true, "Email sent successfully.");
        } catch (MessagingException e) {
            return new SendResult(false, true, "Failed to send email via configured SMTP server: " + e.getMessage());
        }
    }
}
