package com.careroute.service;

import com.careroute.dto.HospitalResponseDto;
import com.careroute.dto.MatchRequestDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AiRankingClient {

    private static final Logger log =
            LoggerFactory.getLogger(AiRankingClient.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.service.url:http://localhost:8000/api/v1/rank}")
    private String aiServiceUrl;

    @Value("${ai.service.enabled:true}")
    private boolean aiServiceEnabled;

    public Optional<List<HospitalResponseDto>> rankHospitalsWithAi(
            MatchRequestDto patientRequest,
            List<HospitalResponseDto> candidateHospitals) {

        if (!aiServiceEnabled) {
            log.info("AI service is disabled. Using baseline ranking.");
            return Optional.empty();
        }

        try {
            Map<String, Object> payload = new HashMap<>();

            // Patient features
            Map<String, Object> patientData = new HashMap<>();

            patientData.put("condition", patientRequest.getCondition());
            patientData.put("urgency", patientRequest.getUrgency());
            patientData.put("specialist", patientRequest.getSpecialist());
            patientData.put("icu", patientRequest.isIcuRequired() ? "Yes" : "No");
            patientData.put("equipment", patientRequest.isEquipmentRequired() ? "Required" : "Not required");
            if (patientRequest.getLocation() != null) {
                patientData.put("location", patientRequest.getLocation());
            }

            if (patientRequest.getPatientLocation() != null) {
                Map<String, Object> coords = new HashMap<>();
                coords.put("lat", patientRequest.getPatientLocation().getLat());
                coords.put("lng", patientRequest.getPatientLocation().getLng());
                patientData.put("patientLocation", coords);
            }

            payload.put("patient", patientData);

            // Hospital features
            List<Map<String, Object>> hospitalList = new ArrayList<>();

            for (HospitalResponseDto hospital : candidateHospitals) {

                Map<String, Object> hospitalData = new HashMap<>();

                hospitalData.put("id", hospital.getId());
                hospitalData.put("name", hospital.getName() != null ? hospital.getName() : "Hospital " + hospital.getId());
                hospitalData.put("address", hospital.getAddress() != null ? hospital.getAddress() : "Bengaluru");
                hospitalData.put("lat", hospital.getLat() != null ? hospital.getLat() : 12.9716);
                hospitalData.put("lng", hospital.getLng() != null ? hospital.getLng() : 77.5946);
                hospitalData.put("phone", hospital.getPhone() != null ? hospital.getPhone() : "0800000000");
                hospitalData.put("beds", hospital.getBeds() != null ? hospital.getBeds() : (hospital.getAvailableIcuBeds() != null ? hospital.getAvailableIcuBeds() : 0));
                hospitalData.put("specialties", hospital.getSpecialties() != null ? hospital.getSpecialties() : java.util.Collections.emptyList());
                hospitalData.put("doctorAvailable", Boolean.TRUE.equals(hospital.getDoctorAvailable()));
                hospitalData.put("equipment", Boolean.TRUE.equals(hospital.getEquipment()));
                hospitalData.put("status", hospital.getStatus() != null ? hospital.getStatus() : "Available");

                hospitalList.add(hospitalData);
            }

            payload.put("candidate_hospitals", hospitalList);
            payload.put("candidateHospitals", hospitalList);

            // Send request to Python AI service
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(payload, headers);

            ResponseEntity<Map<String, Object>> response =
                    restTemplate.exchange(
                            aiServiceUrl,
                            HttpMethod.POST,
                            request,
                            new ParameterizedTypeReference<
                                    Map<String, Object>>() {}
                    );

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                return Optional.empty();
            }

            List<Map<String, Object>> rankedList =
                    objectMapper.convertValue(
                            response.getBody().get("recommendations"),
                            new TypeReference<
                                    List<Map<String, Object>>>() {}
                    );

            if (rankedList == null || rankedList.isEmpty()) {
                return Optional.empty();
            }

            Map<Integer, HospitalResponseDto> originalMap =
                    new HashMap<>();

            for (HospitalResponseDto hospital : candidateHospitals) {
                originalMap.put(hospital.getId(), hospital);
            }

            List<HospitalResponseDto> updatedList = new ArrayList<>();

            for (int i = 0; i < rankedList.size(); i++) {

                Map<String, Object> aiRec = rankedList.get(i);

                Object hospitalIdValue = aiRec.get("id");
                if (hospitalIdValue == null) {
                    hospitalIdValue = aiRec.get("hospitalId");
                }

                if (!(hospitalIdValue instanceof Number)) {
                    continue;
                }

                Integer hospitalId =
                        ((Number) hospitalIdValue).intValue();

                HospitalResponseDto original =
                        originalMap.get(hospitalId);

                if (original == null) {
                    continue;
                }

                Object scoreValue = aiRec.get("score");
                if (scoreValue == null) {
                    scoreValue = aiRec.get("predictedScore");
                }

                if (scoreValue instanceof Number) {
                    original.setScore(
                            ((Number) scoreValue).intValue());
                }

                Object confidenceValue = aiRec.get("confidence");
                if (confidenceValue instanceof Number) {
                    original.setAiConfidence(
                            ((Number) confidenceValue).doubleValue());
                }

                Object reasonsObj = aiRec.get("match_reasons");
                if (reasonsObj == null) {
                    reasonsObj = aiRec.get("decisionFactors");
                }

                List<String> reasons =
                        objectMapper.convertValue(
                                reasonsObj,
                                new TypeReference<List<String>>() {}
                        );

                if (reasons != null && !reasons.isEmpty()) {
                    original.setMatchReasons(new ArrayList<>(reasons));
                    original.setAiFeatureBreakdown(new ArrayList<>(reasons));
                }

                Object distValue = aiRec.get("distance");
                if (distValue instanceof Number) {
                    original.setDistance(((Number) distValue).doubleValue());
                }

                Object etaValue = aiRec.get("eta_minutes");
                if (etaValue instanceof Number) {
                    original.setTravelTimeMinutes(((Number) etaValue).intValue());
                }

                original.setIsAiPredicted(true);
                original.setRank(i + 1);

                updatedList.add(original);
            }

            return updatedList.isEmpty()
                    ? Optional.empty()
                    : Optional.of(updatedList);

        } catch (Exception e) {

            log.warn(
                    "AI service unavailable. Using baseline ranking. {}",
                    e.getMessage()
            );

            return Optional.empty();
        }
    }
}