package com.ouchi.packaging.util;

import com.ouchi.packaging.exception.AppException;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;
import java.util.logging.Logger;

public class EmailUtil {
    private static final Logger LOGGER = Logger.getLogger(EmailUtil.class.getName());
    private final ConfigUtil config = ConfigUtil.getInstance();

    public void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new AppException("Recipient email address is required.");
        }

        String host = config.getSmtpHost();
        int port = config.getSmtpPort();
        String username = config.getSmtpUsername();
        String password = config.getSmtpPassword();
        String from = config.getSmtpFrom();
        boolean tlsEnabled = config.isSmtpTlsEnabled();

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", String.valueOf(port));
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", String.valueOf(tlsEnabled));
        properties.put("mail.smtp.starttls.required", String.valueOf(tlsEnabled));
        properties.put("mail.smtp.ssl.trust", host);
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            LOGGER.info(() -> "Email notification sent to " + to + ".");
        } catch (MessagingException ex) {
            throw new AppException("Failed to send email notification.", ex);
        }
    }
}
