package com.webknot.webtrak.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publish(String topic, String payload) {
        kafkaTemplate.send(topic, payload);
        log.info("Published to topic {}: {}", topic, payload);
    }
}
