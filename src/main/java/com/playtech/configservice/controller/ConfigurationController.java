package com.playtech.configservice.controller;

import com.playtech.configservice.model.Configuration;
import com.playtech.configservice.service.ConfigurationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/configs")
public class ConfigurationController {

    private final ConfigurationService configService;

    public ConfigurationController(ConfigurationService configService) {
        this.configService = configService;
    }

    @GetMapping
    public List<Configuration> getConfigs(@RequestParam(required = false) String serviceName) {
        if (serviceName != null) {
            return configService.getConfigsByService(serviceName);
        }
        return  configService.getAllConfigs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Configuration> getConfigById(@PathVariable Long id) {

        Optional<Configuration> config = configService.getConfigById(id);

        if (config.isPresent()) {
            return ResponseEntity.ok(config.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{serviceName}/{key}")
    public ResponseEntity<Configuration> getConfigByServiceAndKey(
            @PathVariable String serviceName,
            @PathVariable String key) {

        Optional<Configuration> config = configService.getConfig(serviceName, key);

        if (config.isPresent()) {
            return ResponseEntity.ok(config.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Configuration> createConfig(@RequestBody Configuration config) {
        return ResponseEntity.ok(configService.saveConfig(config));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Configuration> updateConfig(
            @PathVariable Long id,
            @RequestBody Configuration config) {

            Optional<Configuration> updatedConfig = configService.updateConfig(id, config);

            if (updatedConfig.isPresent()) {
                return ResponseEntity.ok(updatedConfig.get());
            }
            return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Configuration> deleteConfig(@PathVariable Long id) {
        if(configService.exists(id)){
            configService.deleteConfig(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
