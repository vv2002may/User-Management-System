package com.visitly.userservice.messaging;

import com.visitly.userservice.config.KafkaConfig;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishRegistrationEvent(String email) {
        try {
            Map<String, String> event = Map.of("event", "USER_REGISTERED", "email", email);
            kafkaTemplate.send(KafkaConfig.USER_REGISTRATION_TOPIC, email != null ? email : "", event);
            log.info("Published registration event for user: {}", email);
        } catch (Exception e) {
            log.error("Failed to publish registration event for user: {}", email, e);
        }
    }

    public void publishLoginEvent(String email) {
        try {
            Map<String, String> event = Map.of("event", "USER_LOGGED_IN", "email", email);
            kafkaTemplate.send(KafkaConfig.USER_LOGIN_TOPIC, email != null ? email : "", event);
            log.info("Published login event for user: {}", email);
        } catch (Exception e) {
            log.error("Failed to publish login event for user: {}", email, e);
        }
    }
}

