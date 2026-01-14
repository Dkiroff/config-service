package com.playtech.configservice.service;

import com.playtech.configservice.model.Configuration;
import com.playtech.configservice.repository.ConfigurationRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ConfigurationService {

    private final ConfigurationRepository configRepo;
    private final KafkaProducerService kafkaProducer;

    public ConfigurationService(ConfigurationRepository configRepo, KafkaProducerService kafkaProducer) {
        this.configRepo = configRepo;
        this.kafkaProducer = kafkaProducer;
    }

    public Page<Configuration> getAllConfigs(Pageable pageable) {
        return configRepo.findAll(pageable);
    }

    public Optional<Configuration> getConfigById(Long id) {
        return configRepo.findById(id);
    }

    public Page<Configuration> getConfigsByService(List<String> serviceNames, Pageable pageable) {
        return configRepo.findByServiceNameIn(serviceNames, pageable);
    }

    @Cacheable(value = "configs", key = "#serviceName + '_' + #key")
    public Optional<Configuration> getConfig(String serviceName, String key) {
        return configRepo.findByServiceNameAndKey(serviceName, key);
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public Configuration saveConfig(Configuration config) {
        Configuration savedConfig = configRepo.save(config);

        kafkaProducer.publishUpdate(savedConfig.getServiceName(), savedConfig.getKey(), savedConfig.getValue());

        return savedConfig;
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public Optional<Configuration> updateConfig(Long id, Configuration newConfig) {

        Optional<Configuration> existingBox = configRepo.findById(id);

        if(existingBox.isPresent()) {
            Configuration existingConfig = existingBox.get();

            existingConfig.setValue(newConfig.getValue());
            existingConfig.setActive(newConfig.getActive());

            Configuration savedConfig = configRepo.save(existingConfig);

            kafkaProducer.publishUpdate(savedConfig.getServiceName(), savedConfig.getKey(), savedConfig.getValue());

            return Optional.of(savedConfig);
        }
        return Optional.empty();
    }

    @Transactional
    @CacheEvict(value = "configs", allEntries = true)
    public void deleteConfig(Long id) {
        Configuration config = configRepo.findById(id).orElseThrow();

        configRepo.delete(config);

        kafkaProducer.publishDelete(config.getServiceName(), config.getKey());
    }

    public boolean exists(Long id) {
        return configRepo.existsById(id);
    }
}
