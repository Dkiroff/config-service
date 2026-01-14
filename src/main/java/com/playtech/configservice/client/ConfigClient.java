package com.playtech.configservice.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConfigClient {

    private final Map<String, String> configCache = new ConcurrentHashMap<>();
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${config.client.service-name}")
    private String myServiceName;

    @Value("${config.client.api-url:http://localhost:8080/api/configs}")
    private String configServiceUrl;

    @EventListener(ApplicationReadyEvent.class)
    public void loadInitialConfigs() {
        try {
            String fullUrl = configServiceUrl + "?serviceName=" + myServiceName;
            JsonNode response = restTemplate.getForObject(fullUrl, JsonNode.class);

            if (response != null && response.has("content")) {
                for (JsonNode node : response.get("content")) {
                    configCache.put(node.get("key").asText(), node.get("value").asText());
                }
            }
        } catch (Exception e) {

        }
    }

    public String getString(String key) {
        return configCache.getOrDefault(key, null);
    }

    @KafkaListener(topics = "config-updates", groupId = "${config.client.service-name}-group")
    public void onConfigEvent(String message) {
        try {
            String targetService = extractValue(message, "Service=");
            if (!targetService.equals(myServiceName)) {
                return;
            }

            if (message.startsWith("UPDATE_EVENT")) {
                String key = extractValue(message, "Key=");
                String value = extractValue(message, "Value=");
                configCache.put(key, value);
            } else if (message.startsWith("DELETE_EVENT")) {
                String key = extractValue(message, "Key=");
                configCache.remove(key);
            }
        } catch (Exception e) {}
    }

    private String extractValue(String message, String prefix) {
        int start = message.indexOf(prefix);
        if (start == -1) return "";
        start += prefix.length();
        int end = message.indexOf(",", start);
        if (end == -1) end = message.length();
        return message.substring(start, end).trim();
    }
}