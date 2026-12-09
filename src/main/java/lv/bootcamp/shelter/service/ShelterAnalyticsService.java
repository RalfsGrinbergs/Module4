package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.CsvFilePath;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class ShelterAnalyticsService {

    public ShelterReportData buildReportData(ImportResult importResult) {
        List<Animal> allAnimals = importResult.allAnimals();
        Set<String> uniqueSpecies;
        Map<String, List<Animal>> animalsBySpecies = new HashMap<>();
        List<Animal> animalsNeedingVetInput = new ArrayList<>();
        Map<String, Long> vaccinatedPerSpecies = new TreeMap<>();
        Map<String, Animal> oldestAnimalsPerSpecies = new HashMap<>();
        uniqueSpecies = allAnimals.stream()
                .distinct()
                .map(Animal::getSpecies)
                .collect(Collectors.toCollection(TreeSet::new));

        animalsBySpecies = allAnimals.stream()
                .collect(Collectors.groupingBy(
                        Animal::getSpecies
                ));

        animalsNeedingVetInput = allAnimals.stream()
                .filter(animal -> animal.getOptionalAge().isEmpty())
                .toList();

        oldestAnimalsPerSpecies = allAnimals.stream()
                .filter(animal -> animal.getOptionalAge().isPresent())
                .collect(Collectors.groupingBy(
                        Animal::getSpecies,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(animal -> animal.getOptionalAge().orElseThrow())
                                ), Optional::orElseThrow
                        )));

        vaccinatedPerSpecies = allAnimals.stream()
                .filter(Animal::isVaccinated)
                .collect(Collectors.groupingBy(Animal::getSpecies, TreeMap::new, Collectors.counting()));

        return new ShelterReportData(importResult, uniqueSpecies, animalsBySpecies, animalsNeedingVetInput, vaccinatedPerSpecies, oldestAnimalsPerSpecies);
    }

    public ShelterReportData buildReportData(List<CsvFilePath> csvFiles) {
        List<Animal> allAnimals = new ArrayList<>();
        int totalSkippedRows = 0;
        List<Integer> allInvalidRowNumbers = new ArrayList<>();

        for (CsvFilePath csvFilePath : csvFiles) {
            ImportResult result = csvFilePath.importResult();
            allAnimals.addAll(result.allAnimals());
            totalSkippedRows += result.skippedRows();
            allInvalidRowNumbers.addAll(result.invalidRowNumber());
        }
        ImportResult combinedResult = new ImportResult(
                allAnimals, totalSkippedRows, allInvalidRowNumbers
        );
        return buildReportData(combinedResult);
    }
}
