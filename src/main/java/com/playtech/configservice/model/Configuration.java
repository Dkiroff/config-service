package com.playtech.configservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "configurations",
        indexes = {
        @Index(name = "idx_service_key", columnList = "service_name, config_key")
        },
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"service_name", "config_key"})
        })
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Configuration implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Service Name is required")
    @Column(nullable = false)
    private String serviceName;

    @NotBlank(message = "Key is required")
    @Column(name = "config_key", nullable = false)
    private String key;

    @NotBlank(message = "Value is required")
    @Column(name = "config_value", nullable = false)
    private String value;

    @Column(nullable = false)
    private Boolean active = true;

    @Version
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
