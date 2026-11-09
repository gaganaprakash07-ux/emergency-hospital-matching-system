package com.careroute.service;

import com.careroute.dto.HospitalResponseDto;
import com.careroute.dto.MatchRequestDto;
import com.careroute.entity.Hospital;
import com.careroute.entity.HospitalSpeciality;
import com.careroute.repository.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private final HospitalRepository hospitalRepository;
    private final AiRankingClient aiRankingClient;

    public MatchingService(HospitalRepository hospitalRepository, AiRankingClient aiRankingClient) {
        this.hospitalRepository = hospitalRepository;
        this.aiRankingClient = aiRankingClient;
    }

    @Transactional(readOnly = true)
    public List<HospitalResponseDto> matchHospitals(MatchRequestDto request) {
        List<Hospital> hospitals = hospitalRepository.findAllWithDetails();
        List<HospitalResponseDto> candidates = new ArrayList<>();

        Double pLat = (request.getPatientLocation() != null) ? request.getPatientLocation().getLat() : null;
        Double pLng = (request.getPatientLocation() != null) ? request.getPatientLocation().getLng() : null;

        String reqSpecialist = request.getSpecialist() != null ? request.getSpecialist().trim() : "";
        boolean isIcuNeeded = request.isIcuRequired();
        boolean isEquipNeeded = request.isEquipmentRequired();

        for (Hospital h : hospitals) {
            HospitalResponseDto dto = new HospitalResponseDto();
            dto.setId(h.getHospitalId());
            dto.setName(h.getHospitalName());
            dto.setAddress(h.getAddress() + (h.getCity() != null ? ", " + h.getCity() : ""));
            dto.setCity(h.getCity());
            dto.setPhone(h.getPhone());
            dto.setLat(h.getLatitude());
            dto.setLng(h.getLongitude());

            int beds = (h.getAvailableIcuBeds() != null) ? h.getAvailableIcuBeds() : 0;
            dto.setBeds(beds);
            dto.setTotalIcuBeds(h.getTotalIcuBeds());

            List<String> specialities = h.getSpecialities().stream()
                    .filter(s -> Boolean.TRUE.equals(s.getIsAvailable()))
                    .map(HospitalSpeciality::getSpecialityName)
                    .collect(Collectors.toList());
            dto.setSpecialties(specialities);

            boolean doctorAvailable = "Listed".equalsIgnoreCase(h.getDoctorStatus());
            dto.setDoctorAvailable(doctorAvailable);
            dto.setDoctorStatus(h.getDoctorStatus());

            boolean equipAvailable = "Listed".equalsIgnoreCase(h.getEquipmentStatus());
            dto.setEquipment(equipAvailable);
            dto.setEquipmentStatus(h.getEquipmentStatus());
            dto.setStatus(h.getHospitalStatus());

            // Geo-Spatial Distance via Haversine Formula
            Double distKm = null;
            Integer etaMinutes = null;
            if (pLat != null && pLng != null && h.getLatitude() != null && h.getLongitude() != null) {
                distKm = calculateHaversineDistance(pLat, pLng, h.getLatitude(), h.getLongitude());
                distKm = Math.round(distKm * 10.0) / 10.0;
                etaMinutes = (int) Math.round(distKm * 2.2) + 5;
            }
            dto.setDistance(distKm);
            dto.setTravelTimeMinutes(etaMinutes);

            // Step 3 Suitability Check
            List<String> reasons = new ArrayList<>();
            boolean isSuitable = true;
            String unsuitableReason = null;

            if ("Unavailable".equalsIgnoreCase(h.getHospitalStatus())) {
                isSuitable = false;
                unsuitableReason = "Hospital is currently marked as Unavailable/Closed";
            }

            boolean hasSpecialist = specialities.stream().anyMatch(s -> s.equalsIgnoreCase(reqSpecialist));
            boolean specialistFlexible = reqSpecialist.isEmpty() || "Not sure".equalsIgnoreCase(reqSpecialist);

            if (!specialistFlexible && !hasSpecialist && "Critical".equalsIgnoreCase(request.getUrgency())) {
                isSuitable = false;
                unsuitableReason = "Lacks required specialist (" + reqSpecialist + ") for critical emergency";
            }

            if (isIcuNeeded && beds == 0 && ("Critical".equalsIgnoreCase(request.getUrgency()) || "High".equalsIgnoreCase(request.getUrgency()))) {
                isSuitable = false;
                unsuitableReason = "Zero available ICU beds for emergency requiring ICU admission";
            }

            // Fallback Baseline Multi-Factor Rule Ranking
            int score = 45;
            if (specialistFlexible || hasSpecialist) {
                score += 25;
                if (hasSpecialist) reasons.add("Required specialist (" + reqSpecialist + ") available on duty");
            } else {
                reasons.add("Required specialist not directly listed");
            }

            if (!isIcuNeeded || beds > 0) {
                score += 15;
                if (beds > 0) reasons.add(beds + " ICU beds immediately available");
            } else {
                score -= 25;
                reasons.add("No ICU beds currently available");
            }

            if (!isEquipNeeded || equipAvailable) {
                score += 10;
                if (equipAvailable) reasons.add("Essential emergency medical equipment active");
            } else {
                score -= 15;
                reasons.add("Special medical equipment not listed");
            }

            if (doctorAvailable) {
                score += 5;
                reasons.add("Emergency doctors on standby");
            }

            if (distKm != null) {
                if (distKm <= 5.0) {
                    score += 5;
                    reasons.add("Close proximity (< 5 km, approx. " + etaMinutes + " mins ETA)");
                } else if (distKm > 20.0) {
                    score -= 10;
                    reasons.add("High transit distance (" + distKm + " km, approx. " + etaMinutes + " mins ETA)");
                }
            }

            if (!isSuitable) score = Math.min(score, 35);
            score = Math.max(0, Math.min(99, score));

            dto.setScore(score);
            dto.setIsSuitable(isSuitable);
            dto.setUnsuitableReason(unsuitableReason);
            dto.setMatchReasons(reasons);

            candidates.add(dto);
        }

        // 1. Try AI Microservice first
        Optional<List<HospitalResponseDto>> aiRanked = aiRankingClient.rankHospitalsWithAi(request, candidates);
        if (aiRanked.isPresent()) {
            return aiRanked.get();
        }

        // 2. Fault-Tolerant Fallback Sorting
        candidates.sort((a, b) -> {
            int suitCompare = Boolean.compare(b.getIsSuitable(), a.getIsSuitable());
            if (suitCompare != 0) return suitCompare;

            int scoreCompare = Integer.compare(b.getScore(), a.getScore());
            if (scoreCompare != 0) return scoreCompare;

            if (a.getDistance() != null && b.getDistance() != null) {
                return Double.compare(a.getDistance(), b.getDistance());
            }
            return 0;
        });

        for (int i = 0; i < candidates.size(); i++) {
            candidates.get(i).setRank(i + 1);
        }

        return candidates;
    }

    /**
     * Haversine great-circle distance calculation between two GPS coordinates.
     */
    public static double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}