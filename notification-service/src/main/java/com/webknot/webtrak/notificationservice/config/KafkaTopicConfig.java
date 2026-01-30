package com.webknot.webtrak.notificationservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.topics.leave-request-created:leave-request-created}")
    private String leaveRequestCreatedTopic;

    @Value("${kafka.topics.leave-approved-rejected:leave-approved-rejected}")
    private String leaveApprovedRejectedTopic;

    @Value("${kafka.topics.leave-reminder:leave-reminder}")
    private String leaveReminderTopic;

    @Value("${kafka.topics.time-log-default:time-log-default}")
    private String timeLogDefaultTopic;

    @Bean
    public NewTopic leaveRequestCreatedTopic() {
        return TopicBuilder.name(leaveRequestCreatedTopic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic leaveApprovedRejectedTopic() {
        return TopicBuilder.name(leaveApprovedRejectedTopic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic leaveReminderTopic() {
        return TopicBuilder.name(leaveReminderTopic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic timeLogDefaultTopic() {
        return TopicBuilder.name(timeLogDefaultTopic).partitions(1).replicas(1).build();
    }
}
