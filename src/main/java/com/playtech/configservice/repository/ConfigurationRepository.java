package com.playtech.configservice.repository;

import com.playtech.configservice.model.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {

    Page<Configuration> findByServiceNameIn(List<String> serviceNames, Pageable pageable);

    Optional<Configuration> findByServiceNameAndKey(String serviceName, String key);

}
