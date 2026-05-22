package com.autotransact.controller;

import com.autotransact.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationService.NotificationRecord>> getNotifications() {
        return ResponseEntity.ok(notificationService.getHistory());
    }

    @PostMapping("/test")
    public ResponseEntity<Map<String, String>> triggerTestNotification(@RequestBody Map<String, String> request) {
        String subject = request.getOrDefault("subject", "Test Notification");
        String message = request.getOrDefault("message", "This is a test notification triggered from API.");
        String levelStr = request.getOrDefault("level", "INFO");
        
        NotificationService.NotificationLevel level = "ERROR".equalsIgnoreCase(levelStr) 
            ? NotificationService.NotificationLevel.ERROR 
            : NotificationService.NotificationLevel.INFO;

        if (level == NotificationService.NotificationLevel.ERROR) {
            notificationService.sendAlert(subject, message);
        } else {
            notificationService.sendInfo(subject, message);
        }
        
        return ResponseEntity.ok(Map.of("status", "Notification triggered", "subject", subject, "level", level.name()));
    }
}
