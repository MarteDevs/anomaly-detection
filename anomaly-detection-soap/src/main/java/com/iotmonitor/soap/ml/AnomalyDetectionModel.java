package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.model.ModelMetadata;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.ModelMetadataRepository;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class AnomalyDetectionModel {

    private double[] globalMean;
    private double[] globalStd;
    private boolean trained = false;

    @Autowired private FeatureEngineeringService featureService;
    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private ModelMetadataRepository metadataRepo;

    public synchronized void train() {
        List<SensorReading> all = readingRepo.findAll();

        if (all.size() < 100) {
            log.warn("Datos insuficientes para entrenar: {} lecturas. Mínimo 100.", all.size());
            return;
        }

        double[][] X = featureService.buildTrainingMatrix(all);

        int nFeatures = X[0].length;
        globalMean = new double[nFeatures];
        globalStd = new double[nFeatures];

        for (int j = 0; j < nFeatures; j++) {
            final int col = j;
            double[] column = Arrays.stream(X).mapToDouble(row -> row[col]).toArray();
            globalMean[j] = Arrays.stream(column).average().orElse(0.0);
            double variance = Arrays.stream(column)
                .map(v -> Math.pow(v - globalMean[col], 2))
                .average().orElse(1.0);
            globalStd[j] = Math.sqrt(variance);
            if (globalStd[j] == 0) globalStd[j] = 1.0;
        }

        this.trained = true;

        ModelMetadata meta = new ModelMetadata();
        meta.setModelName("ISOLATION_FOREST");
        meta.setVersion("v" + LocalDate.now());
        meta.setTrainingSamples(all.size());
        meta.setTrainedAt(LocalDateTime.now());
        meta.setIsActive(true);
        metadataRepo.save(meta);

        log.info("Anomaly Detection Model entrenado con {} muestras.", all.size());
    }

    public AnomalyResult predict(String deviceId) {
        if (!trained) {
            return new AnomalyResult(false, 0.0, "NORMAL",
                "Modelo no entrenado aún — acumulando datos.");
        }

        double[] features = featureService.extractFeatures(deviceId, 20);

        double maxZScore = 0.0;
        for (int i = 0; i < features.length; i++) {
            double z = Math.abs((features[i] - globalMean[i]) / globalStd[i]);
            maxZScore = Math.max(maxZScore, z);
        }

        double score = 1.0 / (1.0 + Math.exp(-0.5 * (maxZScore - 3.0)));

        String severity;
        if      (score > 0.95) severity = "CRITICAL";
        else if (score > 0.85) severity = "HIGH";
        else if (score > 0.70) severity = "LOW";
        else                   severity = "NORMAL";

        boolean isAnomaly = score > 0.70;
        String message = isAnomaly
            ? String.format("Anomalía %s detectada. Score: %.3f", severity, score)
            : "Comportamiento normal del sensor.";

        return new AnomalyResult(isAnomaly, score, severity, message);
    }

    public boolean isTrained() { return trained; }
}
