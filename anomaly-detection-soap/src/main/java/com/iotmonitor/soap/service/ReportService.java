package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.SensorReadingRepository;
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

@Service
@Slf4j
public class ReportService {

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private AlertRepository alertRepo;

    public GenerateReportResponse generateReport(GenerateReportRequest req) {
        LocalDateTime from = LocalDateTime.parse(req.getFromDate());
        LocalDateTime to = LocalDateTime.parse(req.getToDate());
        String city = req.getCity();

        List<SensorReading> readings = readingRepo
            .findByCityAndTimestampBetween(city, from, to);
        List<Alert> alerts = alertRepo
            .findByCityAndTimestampBetween(city, from, to);

        try {
            byte[] pdfBytes = generatePdf(city, from, to, readings, alerts);

            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64(Base64.getEncoder().encodeToString(pdfBytes));
            resp.setFileName(String.format("reporte_%s_%s.pdf",
                city.toLowerCase(),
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
                                List<SensorReading> readings, List<Alert> alerts)
            throws DocumentException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        // Title
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.DARK_GRAY);
        doc.add(new Paragraph("Reporte de Monitoreo IoT", titleFont));
        doc.add(new Paragraph(" "));

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        doc.add(new Paragraph("Ciudad: " + city, headerFont));
        doc.add(new Paragraph("Período: " + from + " a " + to, bodyFont));
        doc.add(new Paragraph("Total lecturas: " + readings.size(), bodyFont));
        doc.add(new Paragraph("Total alertas: " + alerts.size(), bodyFont));
        doc.add(new Paragraph(" "));

        // Statistics
        if (!readings.isEmpty()) {
            doc.add(new Paragraph("Estadísticas de Lecturas", headerFont));
            double[] values = readings.stream()
                .mapToDouble(SensorReading::getValue).toArray();
            double mean = Arrays.stream(values).average().orElse(0);
            double max = Arrays.stream(values).max().orElse(0);
            double min = Arrays.stream(values).min().orElse(0);

            doc.add(new Paragraph(
                String.format("Media: %.2f | Máximo: %.2f | Mínimo: %.2f", mean, max, min),
                bodyFont));
            doc.add(new Paragraph(" "));
        }

        // Alerts table
        if (!alerts.isEmpty()) {
            doc.add(new Paragraph("Alertas Generadas", headerFont));
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            String[] headers = {"Dispositivo", "Severidad", "Score", "Mensaje", "Timestamp"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            for (Alert a : alerts) {
                table.addCell(new Phrase(a.getDeviceId(), bodyFont));
                table.addCell(new Phrase(a.getSeverity(), bodyFont));
                table.addCell(new Phrase(
                    String.format("%.3f", a.getAnomalyScore()), bodyFont));
                table.addCell(new Phrase(a.getMessage(), bodyFont));
                table.addCell(new Phrase(a.getTimestamp().toString(), bodyFont));
            }
            doc.add(table);
        }

        doc.close();
        return baos.toByteArray();
    }
}
