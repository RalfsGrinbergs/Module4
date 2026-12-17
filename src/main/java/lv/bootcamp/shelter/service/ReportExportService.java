package lv.bootcamp.shelter.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class ReportExportService {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (date, type, context) ->
                            new JsonPrimitive(date.toString()))
            .setPrettyPrinting()
            .create();

    public void writeReport(Path outputDir, Path sourceFile, ShelterReportData reportData) {
        String baseName = sourceFile.getFileName().toString();
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss")
        );
        Path output = outputDir.resolve(timestamp + "-" + baseName + ".txt");
        try {
            Files.createDirectories(outputDir);
        } catch (IOException e) {
            log.warn("Failed to create a directory: ",e);
            throw new RuntimeException(e);
        }
        try (BufferedWriter br = Files.newBufferedWriter(output, StandardCharsets.UTF_8)){
            br.write("=== Shelter Intake Report ===");
            br.newLine();
            br.newLine();
            br.write("Date generated: " + LocalDate.now());
            br.newLine();
            br.newLine();
            br.write("Total imported: " + reportData.importResult().allAnimals().size());
            br.newLine();
            br.write("Total skipped: " + reportData.importResult().skippedRows());
            br.newLine();
            br.write("Invalid row numbers: " + reportData.importResult().invalidRowNumber());
            br.newLine();
            br.newLine();
            br.write("--- Unique species ---");
            br.newLine();
            br.write(String.join(", ", reportData.uniqueSpecies()));
            br.newLine();
            br.newLine();
            br.write("--- Per-species breakdown ---");
            br.newLine();
            br.write(perSpeciesBreakDown(reportData));
            br.newLine();
            br.newLine();
            br.write("--- Oldest per species ---");
            br.newLine();
            br.write(oldestPerSpecies(reportData));
            br.newLine();
            br.newLine();
            br.write("--- Needs Vet input to determine age ---");
            br.newLine();
            br.write(needingVetInput(reportData));
            br.newLine();
        } catch (IOException e) {
            log.error("Failed to write: ", e);
            throw new RuntimeException(e);
        }

    }

    private String perSpeciesBreakDown(ShelterReportData reportData) {
        StringBuilder result = new StringBuilder();
        reportData.vaccinatedPerSpecies().forEach((species, count) ->
                result.append(String.format("%-8s %d Total, %d Vaccinated %n",
                        species, reportData.animalsBySpecies().get(species).size(), count
                ))
        );
        return result.toString();
    }

    private String oldestPerSpecies(ShelterReportData reportData) {
        StringBuilder result = new StringBuilder();
        for (Animal animal : reportData.oldestAnimalsPerSpecies().values()) {
            result.append(String.format("%-8s %s (age %d)%n",
                    animal.getSpecies(), animal.getName(), animal.getAge()));
        }
        return result.toString();
    }

    private String needingVetInput(ShelterReportData reportData) {
        StringBuilder result = new StringBuilder();
        for (Animal animal : reportData.animalsNeedingVetInput()) {
            result.append(String.format("%s (%s)%n", animal.getName(), animal.getSpecies()));
        }
        return result.toString();
    }

    public void writeJsonReport(Path outputDir, Path sourceFile, ShelterReportData reportData) {
        String baseName = sourceFile.getFileName().toString();
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss"));
        Path output = outputDir.resolve(timestamp + "-JSON" + baseName + ".txt");
        try {
            Files.createDirectories(outputDir);
        } catch (IOException e) {
            log.warn("failed to create a directory: ", e);
            throw new RuntimeException(e);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            GSON.toJson(reportData, writer);
        } catch (IOException e) {
            log.warn("Failed to write: ", e);
            throw new RuntimeException(e);
        }
    }
}