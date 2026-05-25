package com.iotmonitor.soap.ml;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ModelTrainingScheduler {

    @Autowired private AnomalyDetectionModel anomalyModel;
    @Autowired private RiskPredictionModel riskModel;
    @Autowired private PollutionLstmModel pollutionModel;
    @Autowired private WeatherPredictionModel weatherModel;
    @Autowired private EarthquakePredictionModel earthquakeModel;

    @Scheduled(fixedRate = 3600000) // cada 1 hora
    public void retrainAllModels() {
        log.info("Re-entrenando modelos ML...");
        try { anomalyModel.train();    } catch (Exception e) { log.error("Error entrenando AnomalyModel: {}", e.getMessage()); }
        try { riskModel.train();       } catch (Exception e) { log.error("Error entrenando RiskModel: {}", e.getMessage()); }
        try { pollutionModel.train();  } catch (Exception e) { log.error("Error entrenando PollutionModel: {}", e.getMessage()); }
        try { weatherModel.train();    } catch (Exception e) { log.error("Error entrenando WeatherModel: {}", e.getMessage()); }
        try { earthquakeModel.train(); } catch (Exception e) { log.error("Error entrenando EarthquakeModel: {}", e.getMessage()); }
        log.info("Re-entrenamiento de modelos ML completado.");
    }
}
