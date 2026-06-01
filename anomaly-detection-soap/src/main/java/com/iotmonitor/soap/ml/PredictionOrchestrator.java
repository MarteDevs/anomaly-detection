package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.dto.*;
import com.iotmonitor.soap.model.Prediction;
import com.iotmonitor.soap.repository.PredictionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class PredictionOrchestrator {

    @Autowired private RiskPredictionModel riskModel;
    @Autowired private PollutionLstmModel pollutionModel;
    @Autowired private EarthquakePredictionModel earthquakeModel;
    @Autowired private WeatherPredictionModel weatherModel;
    @Autowired private AnomalyDetectionModel anomalyModel;
    @Autowired private PredictionRepository predictionRepo;

    public PredictionResult predictAll(String city, double lat, double lon, int horizonHours) {
        log.info("Orquestando predicciones localizadas para {} ({}, {}), horizonte: {}h",
            city, lat, lon, horizonHours);

        RiskPrediction risk = riskModel.predict(lat, lon);
        PollutionPeak pollution = pollutionModel.predictPeak(lat, lon, horizonHours);
        double earthquakeProb = earthquakeModel.predictProbability(lat, lon);
        WeatherForecast weather = weatherModel.predict(lat, lon, horizonHours);
        
        // Calcular la anomalía al vuelo
        AnomalyResult anomaly = anomalyModel.predict("METEO-" + city.toUpperCase().replace(" ", "") + "-TEMP");
        double anomalyProb = anomaly.isAnomaly() ? anomaly.getScore() : 0.05;

        // Calcular predicción sísmica nacional
        EarthquakePredictionModel.NationalSeismicPrediction natEq = earthquakeModel.predictNational();

        PredictionResult result = new PredictionResult();
        result.setCity(city);
        result.setRiskLevel(risk.getLevel());
        result.setRiskScore(risk.getScore());
        result.setPollutionPeakHour(pollution.getHour());
        result.setPollutionPeakValue(pollution.getValue());
        result.setAnomalyProbability(anomalyProb);
        result.setEarthquakeProbability(earthquakeProb);
        result.setForecastTemperature(weather.getTemperature());
        result.setForecastCondition(weather.getCondition());
        result.setForecastHumidity(weather.getHumidity());
        result.setGeneratedAt(LocalDateTime.now()
            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        result.setPredictedEarthquakeEpicenter(natEq.predictedEpicenter);
        result.setPredictedEarthquakeMagnitude(natEq.predictedMagnitude);
        result.setPredictedEarthquakeTimeFrame(natEq.predictedTimeFrame);
        result.setPredictionJustification(natEq.predictionJustification);

        // Persistir en base de datos
        Prediction entity = new Prediction();
        entity.setCity(city);
        entity.setRiskLevel(risk.getLevel());
        entity.setRiskScore(risk.getScore());
        entity.setPollutionPeakHour(pollution.getHour());
        entity.setPollutionPeakValue(pollution.getValue());
        entity.setAnomalyProbability(anomalyProb);
        entity.setEarthquakeProbability(earthquakeProb);
        entity.setForecastTemperature(weather.getTemperature());
        entity.setForecastCondition(weather.getCondition());
        entity.setGeneratedAt(LocalDateTime.now());
        
        entity.setPredictedEarthquakeEpicenter(natEq.predictedEpicenter);
        entity.setPredictedEarthquakeMagnitude(natEq.predictedMagnitude);
        entity.setPredictedEarthquakeTimeFrame(natEq.predictedTimeFrame);
        entity.setPredictionJustification(natEq.predictionJustification);
        
        predictionRepo.save(entity);

        return result;
    }
}
