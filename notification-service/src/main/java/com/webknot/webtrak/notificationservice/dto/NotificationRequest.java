package com.webknot.webtrak.notificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Publish notification to Kafka (for other services or testing)")
public class NotificationRequest {

    @NotBlank
    @Schema(description = "Topic: leave-request-created, leave-approved-rejected, leave-reminder, time-log-default", required = true)
    private String topic;

    @NotBlank
    @Schema(description = "JSON payload (e.g. {\"managerEmail\":\"m@x.com\",\"employeeName\":\"John\"})", required = true)
    private String payload;
}
