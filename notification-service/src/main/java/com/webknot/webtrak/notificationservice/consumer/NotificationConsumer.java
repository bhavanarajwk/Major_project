package com.webknot.webtrak.notificationservice.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webknot.webtrak.notificationservice.config.NotificationProperties;
import com.webknot.webtrak.notificationservice.entity.NotificationLog;
import com.webknot.webtrak.notificationservice.repository.NotificationLogRepository;
import com.webknot.webtrak.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;
    private final NotificationProperties notificationProperties;
    private final NotificationLogRepository notificationLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "${kafka.topics.leave-request-created:leave-request-created}", groupId = "notification-service-group")
    public void consumeLeaveRequestCreated(String message) {
        log.info("Received leave-request-created: {}", message);
        processAsync(() -> {
            JsonNode node = parseJson(message);
            String to = node != null && node.has("managerEmail") ? node.get("managerEmail").asText() : null;
            String subject = "Leave Request Created";
            String body = node != null ? message : "A new leave request has been submitted.";
            if (to != null) {
                emailService.sendEmailWithBcc(to, notificationProperties.getBccLeaveRequests(), subject, body);
            }
        });
    }

    @KafkaListener(topics = "${kafka.topics.leave-approved-rejected:leave-approved-rejected}", groupId = "notification-service-group")
    public void consumeLeaveApprovedRejected(String message) {
        log.info("Received leave-approved-rejected: {}", message);
        processAsync(() -> {
            JsonNode node = parseJson(message);
            String to = node != null && node.has("employeeEmail") ? node.get("employeeEmail").asText() : null;
            String subject = "Leave Request Update";
            String body = node != null ? message : "Your leave request has been processed.";
            if (to != null) {
                emailService.sendEmail(to, subject, body);
            }
        });
    }

    @KafkaListener(topics = "${kafka.topics.leave-reminder:leave-reminder}", groupId = "notification-service-group")
    public void consumeLeaveReminder(String message) {
        log.info("Received leave-reminder: {}", message);
        processAsync(() -> {
            JsonNode node = parseJson(message);
            String to = node != null && node.has("managerEmail") ? node.get("managerEmail").asText() : null;
            String subject = "Leave Approval Reminder";
            String body = node != null ? message : "Pending leave approval reminder.";
            if (to != null) {
                emailService.sendEmail(to, subject, body);
            }
        });
    }

    @KafkaListener(topics = "${kafka.topics.time-log-default:time-log-default}", groupId = "notification-service-group")
    public void consumeTimeLogDefault(String message) {
        log.info("Received time-log-default: {}", message);
        processAsync(() -> {
            JsonNode node = parseJson(message);
            String to = node != null && node.has("employeeEmail") ? node.get("employeeEmail").asText() : null;
            String subject = "Time Log Reminder";
            String body = node != null ? message : "Please log your time for the recent working days.";
            if (to != null) {
                emailService.sendEmail(to, subject, body);
            }
        });
    }

    private JsonNode parseJson(String message) {
        try {
            return objectMapper.readTree(message);
        } catch (Exception e) {
            log.debug("Message is not JSON: {}", e.getMessage());
            return null;
        }
    }

    private void processAsync(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            log.error("Notification processing failed: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void logNotification(String topic, String payload, boolean success, String errorMessage) {
        try {
            String truncated = payload != null && payload.length() > 4096 ? payload.substring(0, 4096) : payload;
            notificationLogRepository.save(NotificationLog.builder()
                    .topic(topic)
                    .payload(truncated)
                    .status(success ? "SENT" : "FAILED")
                    .sentAt(success ? Instant.now() : null)
                    .errorMessage(errorMessage)
                    .build());
        } catch (Exception ex) {
            log.warn("Could not log notification: {}", ex.getMessage());
        }
    }
}
