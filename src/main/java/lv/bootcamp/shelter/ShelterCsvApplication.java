package lv.bootcamp.shelter;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.service.CsvImportService;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.ReportExportService;
import lv.bootcamp.shelter.service.ShelterAnalyticsService;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class ShelterCsvApplication {

    public static void main(String[] args) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        try {
            Path inputPath = Path.of("src", "main", "resources", "data", "intake.csv");
            Path outputPath = Path.of("output", "upload-report.txt" + timestamp);
            Path outputPathMultiple = Path.of("output", "upload-multipleReport.txt" + timestamp);
            Path jsonOutputPath = Path.of("output", "JsonUpload-report.json" + timestamp);
            Path inputDirection = Path.of("src", "main", "resources", "data");
            CsvImportService importService = new CsvImportService();
            ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
            ReportExportService reportExportService = new ReportExportService();
            ImportResult importResult = importService.importAnimals(inputPath);
            ImportResult importMultipleResult = importService.importMultipleCsv(inputDirection);
            ShelterReportData reportDataMultiplte = analyticsService.buildReportData(importMultipleResult);
            ShelterReportData reportData = analyticsService.buildReportData(importResult);
            reportExportService.writeReport(outputPath, reportData);
            reportExportService.writeReport(outputPathMultiple, reportDataMultiplte);
            reportExportService.writeJsonReport(jsonOutputPath, reportData);
        } catch(RuntimeException e) {
            log.error("Exception occurred:", e);
        }
    }
}
