package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.model.ModelMetadata;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.ModelMetadataRepository;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class AnomalyDetectionModel {

    private boolean trained = false;

    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private ModelMetadataRepository metadataRepo;

    public synchronized void train() {
        long count = recordRepo.count();
        if (count < 100) {
            log.warn("Datos insuficientes para marcar entrenamiento global: {} registros.", count);
            return;
        }

        this.trained = true;

        ModelMetadata meta = new ModelMetadata();
        meta.setModelName("LOCAL_ZSCORE_DEPARMENTAL");
        meta.setVersion("v" + LocalDate.now());
        meta.setTrainingSamples((int) count);
        meta.setTrainedAt(LocalDateTime.now());
        meta.setIsActive(true);
        metadataRepo.save(meta);

        log.info("Modelo de detección de anomalías locales entrenado globalmente con {} muestras.", count);
    }

    public AnomalyResult predict(String deviceId) {
        // Parse departmentCode and metric
        String deptCode = "LIMA";
        boolean isTemp = true;
        if (deviceId != null && deviceId.startsWith("METEO-")) {
            String[] parts = deviceId.split("-");
            if (parts.length >= 3) {
                deptCode = parts[1];
                isTemp = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        // Fetch last 50 records for this specific department
        List<DepartmentWeatherRecord> recent = recordRepo.findRecentByDepartmentCode(deptCode, 50);

        if (recent.size() < 5) {
            return new AnomalyResult(false, 0.0, "NORMAL",
                "Datos históricos locales insuficientes para evaluar anomalías.");
        }

        final boolean isTempMetric = isTemp;
        double[] values = recent.stream()
            .mapToDouble(r -> isTempMetric ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                           : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .filter(v -> v != 0.0)
            .toArray();

        if (values.length < 5) {
            return new AnomalyResult(false, 0.0, "NORMAL", "Falta historial de lecturas válidas.");
        }

        double mean = 0.0;
        for (double v : values) mean += v;
        mean /= values.length;

        double sumSq = 0.0;
        for (double v : values) sumSq += Math.pow(v - mean, 2);
        double std = Math.sqrt(sumSq / values.length);
        if (std < 0.1) std = 0.1; // Evitar división por cero

        double currentValue = values[0];
        double zScore = Math.abs(currentValue - mean) / std;
        
        // Mapear z-score a una probabilidad de anomalía usando sigmoide
        double score = 1.0 / (1.0 + Math.exp(-1.5 * (zScore - 2.5)));

        boolean isAnomaly = zScore > 2.8; // Más de 2.8 desviaciones estándar es anomalía
        String severity = "NORMAL";
        if (isAnomaly) {
            if (zScore > 4.5) severity = "CRITICAL";
            else if (zScore > 3.5) severity = "HIGH";
            else severity = "LOW";
        }

        String message = isAnomaly
            ? String.format("Desviación detectada en %s: Valor %.1f está a %.2f desviaciones del promedio histórico (%.1f).",
                isTempMetric ? "Temperatura" : "AQI Calidad de Aire", currentValue, zScore, mean)
            : "Comportamiento normal del departamento.";

        return new AnomalyResult(isAnomaly, score, severity, message);
    }

    public boolean isTrained() {
        return trained || recordRepo.count() >= 50;
    }
}
