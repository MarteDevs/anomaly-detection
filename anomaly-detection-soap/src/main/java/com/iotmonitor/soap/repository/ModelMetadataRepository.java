package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.ModelMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelMetadataRepository extends JpaRepository<ModelMetadata, Long> {
}
