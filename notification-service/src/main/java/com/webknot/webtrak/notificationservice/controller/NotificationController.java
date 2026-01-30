package com.webknot.webtrak.notificationservice.controller;

import com.webknot.webtrak.notificationservice.dto.NotificationRequest;
import com.webknot.webtrak.notificationservice.service.NotificationProducerService;
import com.webknot.webtrak.notificationservice.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Publish notification to Kafka (for testing or from other services)")
public class NotificationController {

    private final NotificationProducerService notificationProducerService;

    @PostMapping("/publish")
    @Operation(summary = "Publish message to Kafka topic")
    public ResponseEntity<ApiResponse<Map<String, String>>> publish(@Valid @RequestBody NotificationRequest request) {
        notificationProducerService.publish(request.getTopic(), request.getPayload());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(Map.of("status", "accepted", "topic", request.getTopic())));
    }
}
