package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class ReportExportService {

    public void writeReport(Path outputPath, ShelterReportData reportData) {
        try (BufferedWriter br = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            br.write("=== Shelter Intake Report ===");
            br.newLine();
            br.write("Date generated: " + LocalDate.now());
            br.newLine();
            br.newLine();
            br.write("Total imported: " + reportData.importResult().allAnimals().size());
            br.newLine();
            br.write("Total skipped: " + reportData.importResult().skippedRows());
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
        } catch (IOException e) {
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
}