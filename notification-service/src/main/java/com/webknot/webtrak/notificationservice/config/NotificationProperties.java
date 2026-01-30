package com.webknot.webtrak.notificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "notification")
public class NotificationProperties {

    private String fromAddress = "abc@webknot.in";
    private String bccLeaveRequests = "abc@webknot.in";
}
