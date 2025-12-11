package com.visitly.userservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String USER_REGISTRATION_TOPIC = "user.registration.events";
    public static final String USER_LOGIN_TOPIC = "user.login.events";

    @Bean
    public NewTopic userRegistrationTopic() {
        return TopicBuilder.name(USER_REGISTRATION_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic userLoginTopic() {
        return TopicBuilder.name(USER_LOGIN_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }
}

