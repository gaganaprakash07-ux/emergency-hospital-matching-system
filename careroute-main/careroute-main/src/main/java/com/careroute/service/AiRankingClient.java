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

    @Value("${ai.service.url:http://localhost:5000/api/ai/rank}")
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
            patientData.put("icuRequired", patientRequest.isIcuRequired());
            patientData.put("equipmentRequired",
                    patientRequest.isEquipmentRequired());

            if (patientRequest.getPatientLocation() != null) {
                patientData.put("latitude",
                        patientRequest.getPatientLocation().getLat());
                patientData.put("longitude",
                        patientRequest.getPatientLocation().getLng());
            }

            payload.put("patient", patientData);

            // Hospital features
            List<Map<String, Object>> hospitalList = new ArrayList<>();

            for (HospitalResponseDto hospital : candidateHospitals) {

                Map<String, Object> hospitalData = new HashMap<>();

                hospitalData.put("hospitalId", hospital.getId());
                hospitalData.put("hospitalName", hospital.getName());
                hospitalData.put("availableIcuBeds",
                        hospital.getAvailableIcuBeds());
                hospitalData.put("totalIcuBeds",
                        hospital.getTotalIcuBeds());
                hospitalData.put("doctorAvailable",
                        hospital.getDoctorAvailable());
                hospitalData.put("equipmentAvailable",
                        hospital.getEquipment());
                hospitalData.put("specialties",
                        hospital.getSpecialties());
                hospitalData.put("status", hospital.getStatus());
                hospitalData.put("distanceKm", hospital.getDistance());
                hospitalData.put("travelTimeMinutes",
                        hospital.getTravelTimeMinutes());

                hospitalList.add(hospitalData);
            }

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

                Object hospitalIdValue = aiRec.get("hospitalId");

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

                Object scoreValue = aiRec.get("predictedScore");
                Object confidenceValue = aiRec.get("confidence");

                if (scoreValue instanceof Number) {
                    original.setScore(
                            ((Number) scoreValue).intValue());
                }

                if (confidenceValue instanceof Number) {
                    original.setAiConfidence(
                            ((Number) confidenceValue).doubleValue());
                }

                List<String> reasons =
                        objectMapper.convertValue(
                                aiRec.get("decisionFactors"),
                                new TypeReference<List<String>>() {}
                        );

                if (reasons != null && !reasons.isEmpty()) {

                    if (original.getMatchReasons() != null) {
                        original.getMatchReasons().addAll(0, reasons);
                    }

                    original.setAiFeatureBreakdown(reasons);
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