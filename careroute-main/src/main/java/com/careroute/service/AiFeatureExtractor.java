package com.careroute.service;

import com.careroute.dto.MatchRequestDto;
import com.careroute.entity.Hospital;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AiFeatureExtractor {

    /**
     * Extracts normalized, ML-ready numerical feature vectors for Scikit-Learn/XGBoost.
     */
    public Map<String, Object> extractFeatures(MatchRequestDto patient, Hospital hospital, Double distanceKm, Integer travelTimeMinutes) {
        Map<String, Object> features = new LinkedHashMap<>();

        // 1. Specialty Match Feature (0 or 1)
        String requiredSpec = patient.getSpecialist() != null ? patient.getSpecialist().trim().toLowerCase() : "";
        boolean isSpecialistMatched = false;
        if (requiredSpec.isEmpty() || "not sure".equals(requiredSpec)) {
            isSpecialistMatched = true;
        } else if (hospital.getSpecialities() != null) {
            isSpecialistMatched = hospital.getSpecialities().stream()
                    .filter(s -> Boolean.TRUE.equals(s.getIsAvailable()))
                    .anyMatch(s -> s.getSpecialityName().equalsIgnoreCase(requiredSpec));
        }
        features.put("specialist_match", isSpecialistMatched ? 1 : 0);

        // 2. ICU Bed Capacity & Occupancy Ratio
        int availableBeds = hospital.getAvailableIcuBeds() != null ? hospital.getAvailableIcuBeds() : 0;
        int totalBeds = hospital.getTotalIcuBeds() != null && hospital.getTotalIcuBeds() > 0 ? hospital.getTotalIcuBeds() : 1;
        double bedOccupancyRatio = 1.0 - ((double) availableBeds / totalBeds);
        features.put("available_icu_beds", availableBeds);
        features.put("bed_occupancy_ratio", Math.round(bedOccupancyRatio * 100.0) / 100.0);
        features.put("icu_match", (!patient.isIcuRequired() || availableBeds > 0) ? 1 : 0);

        // 3. Equipment & Doctor Readiness
        boolean equipAvailable = "Listed".equalsIgnoreCase(hospital.getEquipmentStatus());
        features.put("equipment_match", (!patient.isEquipmentRequired() || equipAvailable) ? 1 : 0);

        boolean doctorAvailable = "Listed".equalsIgnoreCase(hospital.getDoctorStatus());
        features.put("doctor_available", doctorAvailable ? 1 : 0);

        // 4. Urgency Scalar (1 to 4)
        int urgencyLevel = switch (patient.getUrgency() != null ? patient.getUrgency().toLowerCase() : "") {
            case "critical" -> 4;
            case "high" -> 3;
            case "moderate" -> 2;
            default -> 1;
        };
        features.put("urgency_level", urgencyLevel);

        // 5. Geo-Spatial Features
        features.put("distance_km", distanceKm != null ? distanceKm : 10.0);
        features.put("travel_time_minutes", travelTimeMinutes != null ? travelTimeMinutes : 25);

        return features;
    }
}