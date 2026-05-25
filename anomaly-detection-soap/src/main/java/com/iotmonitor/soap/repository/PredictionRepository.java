package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
}
