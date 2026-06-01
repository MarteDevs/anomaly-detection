package com.iotmonitor.soap.endpoint;

import com.iotmonitor.soap.ml.AnomalyDetectionModel;
import com.iotmonitor.soap.ml.AnomalyResult;
import com.iotmonitor.soap.ml.PredictionOrchestrator;
import com.iotmonitor.soap.service.*;
import com.iotmonitor.soap.dto.PredictionResult;
import com.iotmonitor.soap.ws.*;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Endpoint
public class IotMonitorEndpoint {

    private static final String NS = "http://iotmonitor.com/soap";

    @Autowired private SensorReadingService readingService;
    @Autowired private DeviceService deviceService;
    @Autowired private AlertService alertService;
    @Autowired private ComparisonService comparisonService;
    @Autowired private ReportService reportService;
    @Autowired private AnomalyDetectionModel anomalyModel;
    @Autowired private PredictionOrchestrator orchestrator;
    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    // ── Operation 1: sendReading ──
    @PayloadRoot(namespace = NS, localPart = "sendReadingRequest")
    @ResponsePayload
    public SendReadingResponse sendReading(
            @RequestPayload SendReadingRequest req) {
        return readingService.processReading(req);
    }

    // ── Operation 2: getDeviceStatus ──
    @PayloadRoot(namespace = NS, localPart = "getDeviceStatusRequest")
    @ResponsePayload
    public GetDeviceStatusResponse getDeviceStatus(
            @RequestPayload GetDeviceStatusRequest req) {
        return deviceService.getStatus(req.getDeviceId());
    }

    // ── Operation 3: detectAnomaly ──
    @PayloadRoot(namespace = NS, localPart = "detectAnomalyRequest")
    @ResponsePayload
    public DetectAnomalyResponse detectAnomaly(
            @RequestPayload DetectAnomalyRequest req) {
        AnomalyResult result = anomalyModel.predict(req.getDeviceId());
        DetectAnomalyResponse resp = new DetectAnomalyResponse();
        resp.setAnomaly(result.isAnomaly());
        resp.setAnomalyScore(result.getScore());
        resp.setSeverity(result.getSeverity());
        resp.setMessage(result.getMessage());
        return resp;
    }

    // ── Operation 4: getAlerts ──
    @PayloadRoot(namespace = NS, localPart = "getAlertsRequest")
    @ResponsePayload
    public GetAlertsResponse getAlerts(
            @RequestPayload GetAlertsRequest req) {
        return alertService.getAlerts(req);
    }

    // ── Operation 5: compareDevices ──
    @PayloadRoot(namespace = NS, localPart = "compareDevicesRequest")
    @ResponsePayload
    public CompareDevicesResponse compareDevices(
            @RequestPayload CompareDevicesRequest req) {
        return comparisonService.compare(req.getDeviceId1(), req.getDeviceId2());
    }

    // ── Operation 6: generateReport ──
    @PayloadRoot(namespace = NS, localPart = "generateReportRequest")
    @ResponsePayload
    public GenerateReportResponse generateReport(
            @RequestPayload GenerateReportRequest req) {
        return reportService.generateReport(req);
    }

    // ── Operation 7: getPredictions ──
    @PayloadRoot(namespace = NS, localPart = "getPredictionsRequest")
    @ResponsePayload
    public GetPredictionsResponse getPredictions(
            @RequestPayload GetPredictionsRequest req) {
        PredictionResult result = orchestrator.predictAll(
            req.getCity(), req.getLatitude(), req.getLongitude(), req.getHorizonHours());

        GetPredictionsResponse resp = new GetPredictionsResponse();
        resp.setRiskLevel(result.getRiskLevel());
        resp.setRiskScore(result.getRiskScore());
        resp.setPollutionPeakHour(result.getPollutionPeakHour());
        resp.setPollutionPeakValue(result.getPollutionPeakValue());
        resp.setAnomalyProbability(result.getAnomalyProbability());
        resp.setEarthquakeProbability(result.getEarthquakeProbability());
        resp.setForecastTemperature(result.getForecastTemperature());
        resp.setForecastCondition(result.getForecastCondition());
        resp.setForecastHumidity(result.getForecastHumidity());
        resp.setGeneratedAt(result.getGeneratedAt());
        
        resp.setPredictedEarthquakeEpicenter(result.getPredictedEarthquakeEpicenter());
        resp.setPredictedEarthquakeMagnitude(result.getPredictedEarthquakeMagnitude());
        resp.setPredictedEarthquakeTimeFrame(result.getPredictedEarthquakeTimeFrame());
        resp.setPredictionJustification(result.getPredictionJustification());
        return resp;
    }

    @Autowired private com.iotmonitor.soap.client.UsgsClient usgsClient;

    // ── Operation 8: getRecentEarthquakes ──
    @PayloadRoot(namespace = NS, localPart = "getRecentEarthquakesRequest")
    @ResponsePayload
    public GetRecentEarthquakesResponse getRecentEarthquakes(
            @RequestPayload GetRecentEarthquakesRequest req) {
        
        List<com.iotmonitor.soap.dto.EarthquakeData> list = usgsClient.getLast24Hours();
        
        GetRecentEarthquakesResponse resp = new GetRecentEarthquakesResponse();
        for (com.iotmonitor.soap.dto.EarthquakeData eq : list) {
            GetRecentEarthquakesResponse.EarthquakeInfo info = new GetRecentEarthquakesResponse.EarthquakeInfo();
            info.setMagnitude(eq.getMagnitude());
            info.setPlace(eq.getPlace());
            info.setTime(eq.getTime().toString());
            info.setLatitude(eq.getLatitude());
            info.setLongitude(eq.getLongitude());
            info.setDepth(eq.getDepth());
            resp.getEarthquakes().add(info);
        }
        return resp;
    }

    // ── Operation 9: getEarthquakesByYear ──
    @PayloadRoot(namespace = NS, localPart = "getEarthquakesByYearRequest")
    @ResponsePayload
    public GetEarthquakesByYearResponse getEarthquakesByYear(
            @RequestPayload GetEarthquakesByYearRequest req) {
        
        List<com.iotmonitor.soap.dto.EarthquakeData> list = usgsClient.getEarthquakesByYear(req.getYear(), req.getMinMagnitude());
        
        GetEarthquakesByYearResponse resp = new GetEarthquakesByYearResponse();
        for (com.iotmonitor.soap.dto.EarthquakeData eq : list) {
            GetEarthquakesByYearResponse.EarthquakeInfo info = new GetEarthquakesByYearResponse.EarthquakeInfo();
            info.setMagnitude(eq.getMagnitude());
            info.setPlace(eq.getPlace());
            info.setTime(eq.getTime().toString());
            info.setLatitude(eq.getLatitude());
            info.setLongitude(eq.getLongitude());
            info.setDepth(eq.getDepth());
            resp.getEarthquakes().add(info);
        }
        return resp;
    }

    // ── Operation 10: getHistoricalReadings ──
    @PayloadRoot(namespace = NS, localPart = "getHistoricalReadingsRequest")
    @ResponsePayload
    public GetHistoricalReadingsResponse getHistoricalReadings(
            @RequestPayload GetHistoricalReadingsRequest req) {
        
        String deptCode = req.getDepartmentCode() != null ? req.getDepartmentCode().toUpperCase() : "LIMA";
        int limit = req.getLimit() > 0 ? req.getLimit() : 20;

        List<DepartmentWeatherRecord> records = recordRepo.findRecentByDepartmentCode(deptCode, limit);
        
        GetHistoricalReadingsResponse resp = new GetHistoricalReadingsResponse();
        // Iterar en orden cronológico ascendente para graficar correctamente
        for (int i = records.size() - 1; i >= 0; i--) {
            DepartmentWeatherRecord rec = records.get(i);
            GetHistoricalReadingsResponse.WeatherRecordInfo info = new GetHistoricalReadingsResponse.WeatherRecordInfo();
            info.setTemperature(rec.getTemperature() != null ? rec.getTemperature() : 0.0);
            info.setAirQualityAqi(rec.getAirQualityAqi() != null ? rec.getAirQualityAqi() : 0.0);
            info.setTimestamp(rec.getTimestamp() != null 
                ? rec.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                : "UNKNOWN");
            resp.getReadings().add(info);
        }
        return resp;
    }
}
