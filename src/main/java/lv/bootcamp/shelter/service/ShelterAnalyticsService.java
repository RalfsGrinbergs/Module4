package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.Optional;
import java.util.Map;
import java.util.Comparator;
import java.util.stream.Collectors;

public class ShelterAnalyticsService {

    public ShelterReportData buildReportData(ImportResult importResult) {
        List<Animal> allAnimals = importResult.allAnimals();
        Set<String> uniqueSpecies = new TreeSet<>();
        Map<String, List<Animal>> animalsBySpecies = new HashMap<>();
        List<Animal> animalsNeedingVetInput = new ArrayList<>();
        Map<String, Long> vaccinatedPerSpecies = new HashMap<>();
        Map<String, Animal> oldestAnimalsPerSpecies = new HashMap<>();
        uniqueSpecies = allAnimals.stream()
                .distinct()
                .map(Animal::getSpecies)
                .collect(Collectors.toSet());

        animalsBySpecies = allAnimals.stream()
                .collect(Collectors.groupingBy(
                        Animal::getSpecies
                ));

        animalsNeedingVetInput = allAnimals.stream()
                .filter(animal -> animal.getAge() == null)
                .toList();

        oldestAnimalsPerSpecies = allAnimals.stream()
                .filter(animal -> animal.getAge() != null)
                .collect(Collectors.groupingBy(
                        Animal::getSpecies,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(Animal::getAge)),
                                Optional::orElseThrow
                        )
                ));

        vaccinatedPerSpecies = allAnimals.stream()
                .filter(Animal::isVaccinated)
                .collect(Collectors.groupingBy(Animal::getSpecies, Collectors.counting()));

        return new ShelterReportData(importResult, uniqueSpecies, animalsBySpecies, animalsNeedingVetInput, vaccinatedPerSpecies, oldestAnimalsPerSpecies);
    }
}
