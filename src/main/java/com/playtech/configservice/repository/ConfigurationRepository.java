package com.playtech.configservice.repository;

import com.playtech.configservice.model.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {

    List<Configuration> findByServiceName(String serviceName);

    Optional<Configuration> findByServiceNameAndKey(String serviceName, String key);
}
