package com.webknot.webtrak.notificationservice.service;

import jakarta.mail.MessagingException;

public interface EmailService {

    void sendEmail(String to, String subject, String body);

    void sendEmailWithBcc(String to, String bcc, String subject, String body);
}
