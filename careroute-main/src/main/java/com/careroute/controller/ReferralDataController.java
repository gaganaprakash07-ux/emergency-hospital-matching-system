package com.careroute.controller;

import com.careroute.entity.HospitalSpeciality;
import com.careroute.repository.HospitalRepository;
import com.careroute.repository.HospitalSpecialityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reference")
@CrossOrigin(origins = "*")
public class ReferralDataController {

    private final HospitalSpecialityRepository specialityRepository;
    private final HospitalRepository hospitalRepository;

    public ReferralDataController(HospitalSpecialityRepository specialityRepository, HospitalRepository hospitalRepository) {
        this.specialityRepository = specialityRepository;
        this.hospitalRepository = hospitalRepository;
    }

    /**
     * GET /api/reference/specialties
     * Populates the specialist dropdown dynamically from the database.
     */
    @GetMapping("/specialties")
    public ResponseEntity<List<String>> getRegisteredSpecialties() {
        Set<String> specs = specialityRepository.findAll().stream()
                .map(HospitalSpeciality::getSpecialityName)
                .collect(Collectors.toCollection(TreeSet::new));
        specs.add("Not sure");
        return ResponseEntity.ok(new ArrayList<>(specs));
    }

    /**
     * GET /api/reference/conditions
     * Suggests the default specialist and urgency level based on emergency symptoms.
     */
    @GetMapping("/conditions")
    public ResponseEntity<List<Map<String, String>>> getEmergencyConditions() {
        return ResponseEntity.ok(List.of(
                Map.of("condition", "Chest pain / Suspected AMI", "suggestedSpecialist", "Cardiology", "defaultUrgency", "Critical"),
                Map.of("condition", "Road traffic injury / Trauma", "suggestedSpecialist", "Orthopedics", "defaultUrgency", "High"),
                Map.of("condition", "Stroke symptoms / Facial droop", "suggestedSpecialist", "Neurology", "defaultUrgency", "Critical"),
                Map.of("condition", "Severe breathing difficulty", "suggestedSpecialist", "Critical Care", "defaultUrgency", "Critical"),
                Map.of("condition", "Severe bleeding", "suggestedSpecialist", "General Surgery", "defaultUrgency", "High")
        ));
    }

    /**
     * GET /api/reference/cities
     */
    @GetMapping("/cities")
    public ResponseEntity<List<String>> getServiceCities() {
        List<String> cities = hospitalRepository.findAll().stream()
                .map(h -> h.getCity())
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        return ResponseEntity.ok(cities);
    }
}
