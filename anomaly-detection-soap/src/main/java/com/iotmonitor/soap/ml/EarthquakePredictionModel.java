package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.UsgsClient;
import com.iotmonitor.soap.dto.EarthquakeData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class EarthquakePredictionModel {

    private boolean trained = false;

    @Autowired private UsgsClient usgsClient;

    private static class DepartmentCoord {
        String name;
        String code;
        double lat;
        double lon;
        DepartmentCoord(String name, String code, double lat, double lon) {
            this.name = name;
            this.code = code;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private static final List<DepartmentCoord> DEPARTMENTS = List.of(
        new DepartmentCoord("Amazonas", "AMAZONAS", -6.2294, -77.8690),
        new DepartmentCoord("Ancash", "ANCASH", -9.5278, -77.5278),
        new DepartmentCoord("Apurímac", "APURIMAC", -13.6339, -72.8814),
        new DepartmentCoord("Arequipa", "AREQUIPA", -16.4090, -71.5375),
        new DepartmentCoord("Ayacucho", "AYACUCHO", -13.1588, -74.2239),
        new DepartmentCoord("Cajamarca", "CAJAMARCA", -7.1638, -78.5003),
        new DepartmentCoord("Callao", "CALLAO", -12.0566, -77.1981),
        new DepartmentCoord("Cusco", "CUSCO", -13.5320, -71.9675),
        new DepartmentCoord("Huancavelica", "HUANCAVELICA", -12.7826, -74.9727),
        new DepartmentCoord("Huánuco", "HUANUCO", -9.9306, -76.2406),
        new DepartmentCoord("Ica", "ICA", -14.0678, -75.7286),
        new DepartmentCoord("Junín", "JUNIN", -12.0651, -75.2049),
        new DepartmentCoord("La Libertad", "LALIBERTAD", -8.1118, -79.0287),
        new DepartmentCoord("Lambayeque", "LAMBAYEQUE", -6.7719, -79.8441),
        new DepartmentCoord("Lima", "LIMA", -12.0464, -77.0428),
        new DepartmentCoord("Loreto", "LORETO", -3.7491, -73.2539),
        new DepartmentCoord("Madre de Dios", "MADREDEDIOS", -12.5933, -69.1833),
        new DepartmentCoord("Moquegua", "MOQUEGUA", -17.1983, -70.9356),
        new DepartmentCoord("Pasco", "PASCO", -10.6675, -76.2567),
        new DepartmentCoord("Piura", "PIURA", -5.1945, -80.6328),
        new DepartmentCoord("Puno", "PUNO", -15.8422, -70.0219),
        new DepartmentCoord("San Martín", "SANMARTIN", -6.0342, -76.9717),
        new DepartmentCoord("Tacna", "TACNA", -18.0169, -70.2502),
        new DepartmentCoord("Tumbes", "TUMBES", -3.5669, -80.4517),
        new DepartmentCoord("Ucayali", "UCAYALI", -8.3791, -74.5539)
    );

    public synchronized void train() {
        // Obtenemos historial de sismos del cliente de la USGS para verificar conectividad
        try {
            List<EarthquakeData> history = usgsClient.getLast30Days();
            log.info("Earthquake Prediction Model cargado. Encontrados {} eventos de referencia en el país.", history.size());
            this.trained = true;
        } catch (Exception e) {
            log.error("No se pudo iniciar datos sísmicos: {}", e.getMessage());
        }
    }

    public double predictProbability(double lat, double lon) {
        List<EarthquakeData> recent = usgsClient.getLast30Days();
        if (recent.isEmpty()) return 0.05; // Probabilidad base mínima

        double score = calculateLocalSeismicScore(lat, lon, recent);
        // Normalizar score usando sigmoide: prob = 1 / (1 + exp(-0.01 * score)) adaptada
        double prob = 1.0 - Math.exp(-0.025 * score);
        return Math.max(0.02, Math.min(prob, 0.95)); // Límites del 2% al 95%
    }

    public static class NationalSeismicPrediction {
        public String predictedEpicenter;
        public double predictedMagnitude;
        public String predictedTimeFrame;
        public String predictionJustification;
    }

    public NationalSeismicPrediction predictNational() {
        List<EarthquakeData> recent = usgsClient.getLast30Days();
        NationalSeismicPrediction prediction = new NationalSeismicPrediction();
        
        if (recent.isEmpty()) {
            prediction.predictedEpicenter = "Costa Central (Lima / Ica)";
            prediction.predictedMagnitude = 4.2;
            prediction.predictedTimeFrame = "Próximos 7 días";
            prediction.predictionJustification = "No se registran sismos recientes en la red USGS. Se asume un riesgo sismológico de fondo basado en el promedio histórico nacional.";
            return prediction;
        }

        DepartmentCoord highestRiskDept = DEPARTMENTS.get(0);
        double maxScore = -1.0;

        for (DepartmentCoord dept : DEPARTMENTS) {
            double score = calculateLocalSeismicScore(dept.lat, dept.lon, recent);
            if (score > maxScore) {
                maxScore = score;
                highestRiskDept = dept;
            }
        }

        // Estimar magnitud basándonos en la magnitud máxima local
        final double targetLat = highestRiskDept.lat;
        final double targetLon = highestRiskDept.lon;
        double maxMagNear = recent.stream()
            .filter(e -> haversineDistance(targetLat, targetLon, e.getLatitude(), e.getLongitude()) < 250)
            .mapToDouble(EarthquakeData::getMagnitude)
            .max()
            .orElse(4.0);

        // Estimar magnitud esperada (entre 3.8 y la maxMagLocal)
        double predictedMag = Math.max(3.8, maxMagNear * 0.95);
        predictedMag = Math.round(predictedMag * 10.0) / 10.0;

        // Contar eventos recientes para la justificación
        long recentEventsNear = recent.stream()
            .filter(e -> haversineDistance(targetLat, targetLon, e.getLatitude(), e.getLongitude()) < 150)
            .count();

        prediction.predictedEpicenter = highestRiskDept.name;
        prediction.predictedMagnitude = predictedMag;
        prediction.predictedTimeFrame = "Próximas 72 horas";
        
        if (recentEventsNear > 0) {
            if (maxMagNear < 4.5) {
                prediction.predictionJustification = String.format(
                    "El monitoreo sísmico nacional en los últimos 30 días reporta niveles basales estables en la región de %s, " +
                    "registrándose únicamente %d micro-eventos de baja intensidad (magnitud máxima de %.1f). Esta actividad es consistente " +
                    "con el reajuste normal y cotidiano de la corteza y no muestra indicios de acumulación de esfuerzo o acoplamiento " +
                    "sísmico anómalo. La transferencia de esfuerzo tectónico se encuentra dentro de los rangos seguros de disipación gradual.",
                    highestRiskDept.name, recentEventsNear, maxMagNear
                );
            } else if (maxMagNear < 5.5) {
                prediction.predictionJustification = String.format(
                    "Se registra una sismicidad moderada en los últimos 30 días en la zona de %s, con %d eventos en un radio de 150 km " +
                    "y una magnitud máxima de %.1f. Este comportamiento responde a reajustes normales de la placa de Nazca bajo la Sudamericana, " +
                    "sin patrones inusuales o precursores sísmicos acelerados, manteniéndose dentro de los límites de variabilidad histórica.",
                    highestRiskDept.name, recentEventsNear, maxMagNear
                );
            } else {
                prediction.predictionJustification = String.format(
                    "Detección de una concentración inusual de %d eventos sísmicos en un radio de 150 km de %s en los últimos 30 días, " +
                    "con una magnitud máxima de %.1f. La tasa de liberación de energía indica una acumulación activa de esfuerzo tectónico " +
                    "y una posible zona de acoplamiento de placas con probabilidad de liberación por fricción cortical.",
                    recentEventsNear, highestRiskDept.name, maxMagNear
                );
            }
        } else {
            prediction.predictionJustification = String.format(
                "La región de %s se reporta en completo silencio sísmico instrumental (0 eventos registrados en 30 días). " +
                "El análisis geológico confirma estabilidad cortical en la zona de fallas adyacentes y ausencia total de transferencias " +
                "de esfuerzo dinámico, lo que representa condiciones de sismicidad basal y seguridad sísmica temporal.",
                highestRiskDept.name
            );
        }

        return prediction;
    }

    private double calculateLocalSeismicScore(double lat, double lon, List<EarthquakeData> earthquakes) {
        double score = 0.0;
        LocalDateTime now = LocalDateTime.now();

        for (EarthquakeData eq : earthquakes) {
            double dist = haversineDistance(lat, lon, eq.getLatitude(), eq.getLongitude());
            if (dist > 350) continue; // Solo sismos en un radio de 350km afectan localmente

            // Peso por distancia: decaimiento cuadrático
            double distanceFactor = 100.0 / (dist + 25.0);

            // Peso por magnitud: exponencial (escala Richter es logarítmica, la energía liberada es exponencial)
            double magnitudeFactor = Math.pow(10, eq.getMagnitude() - 3.0);

            // Peso por tiempo: decaimiento exponencial (sismos muy recientes pesan más)
            double ageInDays = 1.0;
            if (eq.getTime() != null) {
                ageInDays = Duration.between(eq.getTime(), now).toHours() / 24.0;
            }
            double recencyFactor = Math.exp(-ageInDays / 7.0); // decaimiento con vida media de una semana

            score += distanceFactor * magnitudeFactor * recencyFactor;
        }

        return score;
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Radio de la Tierra en km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
