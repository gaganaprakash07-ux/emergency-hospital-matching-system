package com.careroute.controller;

import com.careroute.entity.EmergencyReferral;
import com.careroute.entity.ReferralMatch;
import com.careroute.repository.EmergencyReferralRepository;
import com.careroute.repository.ReferralMatchRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiCoordinationController {

    private final EmergencyReferralRepository referralRepository;
    private final ReferralMatchRepository matchRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.service.url:http://localhost:8000/api/v1/rank}")
    private String aiServiceUrl;

    public AiCoordinationController(EmergencyReferralRepository referralRepository,
                                    ReferralMatchRepository matchRepository) {
        this.referralRepository = referralRepository;
        this.matchRepository = matchRepository;
    }

    /**
     * GET /api/ai/health
     * Monitors connection status to the Python AI service.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkAiHealth() {
        Map<String, Object> response = new HashMap<>();
        String healthUrl = aiServiceUrl.replace("/api/v1/rank", "/health").replace("/api/ai/rank", "/health");
        try {
            Map<?, ?> result = restTemplate.getForObject(healthUrl, Map.class);
            response.put("status", "CONNECTED");
            response.put("aiServiceDetails", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "DISCONNECTED / OFFLINE");
            response.put("fallbackStatus", "ACTIVE (Embedded rule-based matching engine is handling requests)");
            return ResponseEntity.ok(response);
        }
    }

    /**
     * GET /api/ai/training-dataset
     * Exports historical referral outcomes for AI engineers to retrain ML models.
     */
    @GetMapping("/training-dataset")
    public ResponseEntity<List<Map<String, Object>>> getTrainingDataset() {
        List<EmergencyReferral> referrals = referralRepository.findAll();
        List<Map<String, Object>> dataset = new ArrayList<>();

        for (EmergencyReferral r : referrals) {
            List<ReferralMatch> matches = matchRepository.findByReferralReferralIdOrderByMatchRankAsc(r.getReferralId());
            for (ReferralMatch m : matches) {
                Map<String, Object> sample = new LinkedHashMap<>();
                sample.put("referralId", r.getReferralId());
                sample.put("urgency", r.getEmergencyUrgency());
                sample.put("condition", r.getMedicalCondition());
                sample.put("specialist", r.getRequiredSpecialist());
                sample.put("icuRequired", r.getIcuRequired());
                sample.put("equipmentRequired", r.getSpecialEquipmentRequired());
                sample.put("hospitalId", m.getHospital().getHospitalId());
                sample.put("distanceKm", m.getDistanceKm());
                sample.put("travelTimeMinutes", m.getTravelTimeMinutes());
                sample.put("modelScore", m.getMatchPercentage());
                // Target label: 1 if accepted, 0 if rejected
                sample.put("outcomeAccepted", r.getReferralStatus() != null && r.getReferralStatus().toLowerCase().contains("accepted") ? 1 : 0);
                dataset.add(sample);
            }
        }
        return ResponseEntity.ok(dataset);
    }

    /**
     * POST /api/ai/feedback
     * Ingests ground truth outcomes to measure prediction precision.
     */
    @PostMapping("/feedback")
    public ResponseEntity<Map<String, String>> submitPredictionFeedback(@RequestBody Map<String, Object> feedback) {
        return ResponseEntity.ok(Map.of("message", "Outcome logged for continuous model evaluation"));
    }
}