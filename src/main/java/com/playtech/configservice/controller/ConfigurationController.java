package com.playtech.configservice.controller;

import com.playtech.configservice.model.Configuration;
import com.playtech.configservice.service.ConfigurationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @Operation(summary = "Get all configurations", description = "Retrieves a paginated list of configurations. You can optionally filter by 'serviceName'.")
    @GetMapping
    public Page<Configuration> getConfigs(
            @RequestParam(name = "serviceName", required = false) List<String> serviceNames,
            @ParameterObject
            @PageableDefault(size = 20)
            Pageable pageable ){

        if (serviceNames != null && !serviceNames.isEmpty()) {
            return configService.getConfigsByService(serviceNames, pageable);
        }
        return configService.getAllConfigs(pageable);
    }

    @Operation(summary = "Get configuration by ID", description = "Retrieves a single configuration using its unique id.")
    @GetMapping("/{id}")
    public ResponseEntity<Configuration> getConfigById(@PathVariable Long id) {

        Optional<Configuration> config = configService.getConfigById(id);

        if (config.isPresent()) {
            return ResponseEntity.ok(config.get());
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Get specific configuration", description = "Retrieves a specific configuration based on 'serviceName' and 'key'.")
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

    @Operation(summary = "Create configuration", description = "Creates a new configuration. 'serviceName', 'key', and 'value' are required.")
    @PostMapping
    public ResponseEntity<Configuration> createConfig(@Valid @RequestBody Configuration config) {
        return ResponseEntity.ok(configService.saveConfig(config));
    }

    @Operation(summary = "Update configuration", description = "Updates only the value and active status of a Configuration. Variables 'serviceName' and 'key' will be ignored are required but will be ignored during the update.")
    @PutMapping("/{id}")
    public ResponseEntity<Configuration> updateConfig(
            @PathVariable Long id,
            @Valid @RequestBody Configuration config) {

            Optional<Configuration> updatedConfig = configService.updateConfig(id, config);

            if (updatedConfig.isPresent()) {
                return ResponseEntity.ok(updatedConfig.get());
            }
            return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Delete configuration", description = "Permanently removes a configuration by id.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Configuration> deleteConfig(@PathVariable Long id) {
        if(configService.exists(id)){
            configService.deleteConfig(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
