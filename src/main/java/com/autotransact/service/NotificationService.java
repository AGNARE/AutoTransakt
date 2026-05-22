package com.autotransact.service;

import com.autotransact.config.AppProperties;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final JavaMailSender mailSender;
    private final AppProperties appProperties;
    
    // In-memory storage for demonstration/history
    private final List<NotificationRecord> history = new CopyOnWriteArrayList<>();
    private static final int MAX_HISTORY = 50;

    public NotificationService(JavaMailSender mailSender, AppProperties appProperties) {
        this.mailSender = mailSender;
        this.appProperties = appProperties;
    }

    @Async
    public void sendAlert(String subject, String message) {
        sendNotification(subject, message, NotificationLevel.ERROR);
    }

    @Async
    public void sendInfo(String subject, String message) {
        sendNotification(subject, message, NotificationLevel.INFO);
    }

    private void sendNotification(String subject, String message, NotificationLevel level) {
        if (!appProperties.getNotifications().isEnabled()) {
            log.debug("Notifications are disabled. Skipping {}: {}", level, subject);
            return;
        }

        log.info("Processing {} notification: {}", level, subject);
        
        // Save to history for demonstration
        addHistory(subject, message, level);

        if (level == NotificationLevel.ERROR) {
            log.error("ALERT [{}]: {}", subject, message);
        } else {
            log.info("NOTIFICATION [{}]: {}", subject, message);
        }

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(appProperties.getNotifications().getAdminEmail());
            mailMessage.setSubject("AutoTransact " + (level == NotificationLevel.ERROR ? "Alert: " : "Info: ") + subject);
            mailMessage.setText(message);
            mailSender.send(mailMessage);
            log.info("Email {} sent successfully to {}", level, appProperties.getNotifications().getAdminEmail());
        } catch (Exception e) {
            log.warn("Failed to send email {}: {}. This is expected if no SMTP server is configured.", level, e.getMessage());
        }
    }

    private synchronized void addHistory(String subject, String message, NotificationLevel level) {
        if (history.size() >= MAX_HISTORY) {
            history.remove(0);
        }
        history.add(new NotificationRecord(subject, message, level, LocalDateTime.now()));
    }

    public List<NotificationRecord> getHistory() {
        List<NotificationRecord> copy = new ArrayList<>(history);
        Collections.reverse(copy);
        return copy;
    }

    public enum NotificationLevel { INFO, ERROR }

    public record NotificationRecord(String subject, String message, NotificationLevel level, LocalDateTime timestamp) {}
}
