package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.ws.GenerateReportRequest;
import com.iotmonitor.soap.ws.GenerateReportResponse;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReportService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private AlertRepository alertRepo;

    private static final Map<String, String> CITY_TO_CODE = Map.ofEntries(
        Map.entry("Amazonas", "AMAZONAS"),
        Map.entry("Ancash", "ANCASH"),
        Map.entry("Apurímac", "APURIMAC"),
        Map.entry("Arequipa", "AREQUIPA"),
        Map.entry("Ayacucho", "AYACUCHO"),
        Map.entry("Cajamarca", "CAJAMARCA"),
        Map.entry("Callao", "CALLAO"),
        Map.entry("Cusco", "CUSCO"),
        Map.entry("Huancavelica", "HUANCAVELICA"),
        Map.entry("Huánuco", "HUANUCO"),
        Map.entry("Ica", "ICA"),
        Map.entry("Junín", "JUNIN"),
        Map.entry("La Libertad", "LALIBERTAD"),
        Map.entry("Lambayeque", "LAMBAYEQUE"),
        Map.entry("Lima", "LIMA"),
        Map.entry("Loreto", "LORETO"),
        Map.entry("Madre de Dios", "MADREDEDIOS"),
        Map.entry("Moquegua", "MOQUEGUA"),
        Map.entry("Pasco", "PASCO"),
        Map.entry("Piura", "PIURA"),
        Map.entry("Puno", "PUNO"),
        Map.entry("San Martín", "SANMARTIN"),
        Map.entry("Tacna", "TACNA"),
        Map.entry("Tumbes", "TUMBES"),
        Map.entry("Ucayali", "UCAYALI")
    );

    public GenerateReportResponse generateReport(GenerateReportRequest req) {
        LocalDateTime from = parseDateTime(req.getFromDate());
        LocalDateTime to = parseDateTime(req.getToDate());
        String city = req.getCity();

        String deptCode = CITY_TO_CODE.getOrDefault(city, "LIMA");

        List<DepartmentWeatherRecord> readings = recordRepo
            .findByDepartmentCodeAndTimestampBetween(deptCode, from, to);
        List<Alert> alerts = alertRepo
            .findByCityAndTimestampBetween(city, from, to);

        try {
            byte[] pdfBytes = generatePdf(city, from, to, readings, alerts);

            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64(Base64.getEncoder().encodeToString(pdfBytes));
            resp.setFileName(String.format("reporte_%s_%s.pdf",
                city.toLowerCase().replace(" ", "_"),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))));
            resp.setGeneratedAt(LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            return resp;
        } catch (Exception e) {
            log.error("Error generando PDF: {}", e.getMessage(), e);
            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64("");
            resp.setFileName("error.pdf");
            resp.setGeneratedAt(LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            return resp;
        }
    }

    private byte[] generatePdf(String city, LocalDateTime from, LocalDateTime to,
                                List<DepartmentWeatherRecord> readings, List<Alert> alerts)
            throws DocumentException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        // Title
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.DARK_GRAY);
        doc.add(new Paragraph("Reporte Meteorologico y Ambiental", titleFont));
        doc.add(new Paragraph(" "));

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        doc.add(new Paragraph("Departamento: " + city, headerFont));
        doc.add(new Paragraph("Periodo: " + from.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + 
            " a " + to.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
        doc.add(new Paragraph("Total registros: " + readings.size(), bodyFont));
        doc.add(new Paragraph("Total alertas: " + alerts.size(), bodyFont));
        doc.add(new Paragraph(" "));

        // Statistics
        if (!readings.isEmpty()) {
            doc.add(new Paragraph("Estadisticas Climaticas de Temperatura", headerFont));
            double[] temps = readings.stream()
                .mapToDouble(r -> r.getTemperature() != null ? r.getTemperature() : 0.0)
                .toArray();
            double meanTemp = Arrays.stream(temps).average().orElse(0);
            double maxTemp = Arrays.stream(temps).max().orElse(0);
            double minTemp = Arrays.stream(temps).min().orElse(0);

            doc.add(new Paragraph(
                String.format("Media: %.2f °C | Maximo: %.2f °C | Minimo: %.2f °C", meanTemp, maxTemp, minTemp),
                bodyFont));
            
            doc.add(new Paragraph("Estadisticas de Calidad de Aire (AQI)", headerFont));
            double[] aqis = readings.stream()
                .mapToDouble(r -> r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0)
                .toArray();
            double meanAqi = Arrays.stream(aqis).average().orElse(0);
            double maxAqi = Arrays.stream(aqis).max().orElse(0);

            doc.add(new Paragraph(
                String.format("Media AQI: %.1f | Maximo AQI: %.1f", meanAqi, maxAqi),
                bodyFont));
            doc.add(new Paragraph(" "));
        }

        // Alerts table
        if (!alerts.isEmpty()) {
            doc.add(new Paragraph("Alertas Generadas", headerFont));
            doc.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            String[] headers = {"Métrica", "Severidad", "Score", "Mensaje"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            for (Alert a : alerts) {
                String metricLabel = a.getDeviceId();
                if (metricLabel != null) {
                    if (metricLabel.endsWith("-TEMP")) {
                        metricLabel = "Temperatura Climatológica";
                    } else if (metricLabel.endsWith("-AQI")) {
                        metricLabel = "Calidad del Aire (AQI)";
                    }
                }
                table.addCell(new Phrase(metricLabel, bodyFont));
                table.addCell(new Phrase(a.getSeverity(), bodyFont));
                table.addCell(new Phrase(
                    String.format("%.3f", a.getAnomalyScore()), bodyFont));
                table.addCell(new Phrase(a.getMessage(), bodyFont));
            }
            doc.add(table);
        }

        doc.close();
        return baos.toByteArray();
    }

    private LocalDateTime parseDateTime(String str) {
        if (str == null || str.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(str);
        } catch (Exception e) {
            try {
                return java.time.OffsetDateTime.parse(str).toLocalDateTime();
            } catch (Exception ex) {
                return LocalDateTime.now();
            }
        }
    }
}
