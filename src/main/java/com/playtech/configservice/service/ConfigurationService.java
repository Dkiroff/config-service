package com.playtech.configservice.service;

import com.playtech.configservice.model.Configuration;
import com.playtech.configservice.repository.ConfigurationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConfigurationService {

    private final ConfigurationRepository configRepo;

    public ConfigurationService(ConfigurationRepository configRepo) {
        this.configRepo = configRepo;
    }

    public List<Configuration> getAllConfigs() {
        return configRepo.findAll();
    }

    public Optional<Configuration> getConfigById(Long id) {
        return configRepo.findById(id);
    }

    public List<Configuration> getConfigsByService(String serviceName) {
        return configRepo.findByServiceName(serviceName);
    }

    public Optional<Configuration> getConfig(String serviceName, String key) {
        return configRepo.findByServiceNameAndKey(serviceName, key);
    }

    public Configuration saveConfig(Configuration config) {
        return configRepo.save(config);
    }

    public Optional<Configuration> updateConfig(Long id, Configuration newConfig) {

        Optional<Configuration> existingBox = configRepo.findById(id);

        if(existingBox.isPresent()) {
            Configuration existingConfig = existingBox.get();

            existingConfig.setValue(newConfig.getValue());
            existingConfig.setActive(newConfig.getActive());

            return Optional.of(configRepo.save(existingConfig));
        }
        return Optional.empty();
    }

    public void deleteConfig(Long id) {
        configRepo.deleteById(id);
    }

    public boolean exists(Long id) {
        return configRepo.existsById(id);
    }
}
