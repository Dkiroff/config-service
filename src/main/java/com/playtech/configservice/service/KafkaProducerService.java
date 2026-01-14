package com.playtech.configservice.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUpdate(String serviceName, String key, String value) {

        String message = String.format("UPDATE_EVENT: Service=%s, Key=%s, Value=%s", serviceName, key, value);

        kafkaTemplate.send("config-updates", message);

        System.out.println("Kafka message - " + message);
    }

    public void publishDelete(String serviceName, String key) {
        String message = String.format("DELETE_EVENT: Service=%s, Key=%s", serviceName, key);

        kafkaTemplate.send("config-updates", message);

        System.out.println("Kafka message - " + message);
    }
}
