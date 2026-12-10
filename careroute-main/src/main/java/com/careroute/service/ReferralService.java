package com.careroute.service;

import com.careroute.dto.HospitalResponseDto;
import com.careroute.dto.MatchRequestDto;
import com.careroute.dto.ReferralRequestDto;
import com.careroute.dto.ReferralResponseDto;
import com.careroute.entity.*;
import com.careroute.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReferralService {

    private final EmergencyReferralRepository referralRepository;
    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;
    private final ReferralMatchRepository matchRepository;
    private final MatchingService matchingService;
    private final ReferralStatusHistoryRepository historyRepository;

    public ReferralService(EmergencyReferralRepository referralRepository,
                           PatientRepository patientRepository,
                           HospitalRepository hospitalRepository,
                           ReferralMatchRepository matchRepository,
                           MatchingService matchingService,
                           ReferralStatusHistoryRepository historyRepository) {
        this.referralRepository = referralRepository;
        this.patientRepository = patientRepository;
        this.hospitalRepository = hospitalRepository;
        this.matchRepository = matchRepository;
        this.matchingService = matchingService;
        this.historyRepository = historyRepository;
    }

    /**
     * 1. Creates an emergency referral, saves the patient record,
     * links the target hospital, and computes/stores ranked matches.
     */
    @Transactional
    public ReferralResponseDto createReferral(ReferralRequestDto request) {

        Patient patient = null;

        if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
            patient = patientRepository.findByPhone(request.getPhone().trim()).orElse(null);
        }

        if (patient == null) {
            patient = new Patient();
            patient.setPatientName(request.getPatientName() != null
                    ? request.getPatientName() : "Emergency Patient");
            patient.setAge(request.getAge());
            patient.setGender(request.getGender());
            patient.setPhone(request.getPhone());
            patient.setPatientLocation(request.getLocation());
            patient = patientRepository.save(patient);
        }

        Hospital hospital = null;

        if (request.getHospitalId() != null) {
            hospital = hospitalRepository.findById(request.getHospitalId()).orElse(null);
        }

        EmergencyReferral referral = new EmergencyReferral();
        referral.setPatient(patient);
        referral.setHospital(hospital);
        referral.setMedicalCondition(request.getCondition() != null
                ? request.getCondition() : "Emergency");
        referral.setEmergencyUrgency(request.getUrgency() != null
                ? request.getUrgency() : "High");
        referral.setRequiredSpecialist(request.getSpecialist() != null
                ? request.getSpecialist() : "Emergency Medicine");
        referral.setIcuRequired(Boolean.TRUE.equals(request.getIcuRequired()));
        referral.setSpecialEquipmentRequired(
                Boolean.TRUE.equals(request.getSpecialEquipmentRequired()));
        referral.setPatientLocation(request.getLocation() != null
                ? request.getLocation() : "Unknown");
        referral.setPatientLatitude(request.getPatientLatitude());
        referral.setPatientLongitude(request.getPatientLongitude());
        referral.setAmbulanceEtaMinutes(request.getAmbulanceEtaMinutes());

        // Use a status accepted by the database.
        referral.setReferralStatus("Pending");

        EmergencyReferral savedReferral = referralRepository.save(referral);

        historyRepository.save(new ReferralStatusHistory(
                savedReferral,
                null,
                "Pending",
                "Initial referral request created",
                "SYSTEM"
        ));

        MatchRequestDto matchReq = new MatchRequestDto();
        matchReq.setCondition(referral.getMedicalCondition());
        matchReq.setUrgency(referral.getEmergencyUrgency());
        matchReq.setSpecialist(referral.getRequiredSpecialist());
        matchReq.setIcu(referral.getIcuRequired() ? "Yes" : "No");
        matchReq.setEquipment(referral.getSpecialEquipmentRequired()
                ? "Required" : "Not required");

        if (request.getPatientLatitude() != null
                && request.getPatientLongitude() != null) {
            matchReq.setPatientLocation(
                    new MatchRequestDto.CoordinatesDto(
                            request.getPatientLatitude(),
                            request.getPatientLongitude()
                    )
            );
        }

        List<HospitalResponseDto> ranked = matchingService.matchHospitals(matchReq);

        for (HospitalResponseDto m : ranked) {
            Hospital h = hospitalRepository.findById(m.getId()).orElse(null);

            if (h != null) {
                ReferralMatch rm = new ReferralMatch(
                        savedReferral,
                        h,
                        m.getScore(),
                        m.getRank(),
                        m.getDistance(),
                        m.getTravelTimeMinutes()
                );
                matchRepository.save(rm);
            }
        }

        return mapToDto(savedReferral);
    }

    /**
     * 2. Updates the referral status and records the change.
     */
    @Transactional
    public ReferralResponseDto updateStatus(String referralIdStr,
                                            String status,
                                            String rejectionReason) {

        Integer id = parseId(referralIdStr);

        EmergencyReferral referral = referralRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Referral not found with ID: " + referralIdStr));

        String oldStatus = referral.getReferralStatus();

        // Convert demo status labels to database-supported statuses.
        String normalizedStatus = status == null ? "" : status.trim()
                .replaceAll("\\s*\\(demo\\)$", "");

        if (!Set.of("Pending", "Accepted", "Rejected", "Completed")
                .contains(normalizedStatus)) {
            throw new IllegalArgumentException(
                    "Invalid referral status: " + status);
        }

        referral.setReferralStatus(normalizedStatus);

        if (rejectionReason != null && !rejectionReason.isBlank()) {
            referral.setRejectionReason(rejectionReason);
        }

        EmergencyReferral updated = referralRepository.save(referral);

        historyRepository.save(new ReferralStatusHistory(
                updated,
                oldStatus,
                normalizedStatus,
                rejectionReason,
                "HOSPITAL_STAFF"
        ));

        return mapToDto(updated);
    }

    /**
     * 3. Finds the next suitable alternative hospital after rejection.
     */
    @Transactional
    public ReferralResponseDto createNextAlternativeReferral(String referralIdStr) {

        Integer id = parseId(referralIdStr);

        EmergencyReferral previousReferral = referralRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Referral not found with ID: " + referralIdStr));

        List<EmergencyReferral> patientReferrals;

        if (previousReferral.getPatient() != null
                && previousReferral.getPatient().getPhone() != null) {

            patientReferrals = referralRepository.findAll().stream()
                    .filter(r -> r.getPatient() != null
                            && previousReferral.getPatient().getPhone()
                            .equals(r.getPatient().getPhone()))
                    .collect(Collectors.toList());

        } else {
            patientReferrals = List.of(previousReferral);
        }

        Set<Integer> triedHospitalIds = patientReferrals.stream()
                .map(r -> r.getHospital() != null
                        ? r.getHospital().getHospitalId() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        MatchRequestDto matchReq = new MatchRequestDto();
        matchReq.setCondition(previousReferral.getMedicalCondition());
        matchReq.setUrgency(previousReferral.getEmergencyUrgency());
        matchReq.setSpecialist(previousReferral.getRequiredSpecialist());
        matchReq.setIcu(previousReferral.getIcuRequired() ? "Yes" : "No");
        matchReq.setEquipment(previousReferral.getSpecialEquipmentRequired()
                ? "Required" : "Not required");

        if (previousReferral.getPatientLatitude() != null
                && previousReferral.getPatientLongitude() != null) {
            matchReq.setPatientLocation(
                    new MatchRequestDto.CoordinatesDto(
                            previousReferral.getPatientLatitude(),
                            previousReferral.getPatientLongitude()
                    )
            );
        }

        List<HospitalResponseDto> ranked = matchingService.matchHospitals(matchReq);

        HospitalResponseDto nextHospitalDto = ranked.stream()
                .filter(h -> !triedHospitalIds.contains(h.getId()))
                .filter(h -> Boolean.TRUE.equals(h.getIsSuitable()))
                .findFirst()
                .orElse(null);

        if (nextHospitalDto == null) {
            throw new IllegalStateException(
                    "No further suitable alternative hospitals available in current region.");
        }

        Hospital nextHospital = hospitalRepository.findById(nextHospitalDto.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Next hospital not found in database."));

        EmergencyReferral nextReferral = new EmergencyReferral();
        nextReferral.setPatient(previousReferral.getPatient());
        nextReferral.setHospital(nextHospital);
        nextReferral.setMedicalCondition(previousReferral.getMedicalCondition());
        nextReferral.setEmergencyUrgency(previousReferral.getEmergencyUrgency());
        nextReferral.setRequiredSpecialist(previousReferral.getRequiredSpecialist());
        nextReferral.setIcuRequired(previousReferral.getIcuRequired());
        nextReferral.setSpecialEquipmentRequired(
                previousReferral.getSpecialEquipmentRequired());
        nextReferral.setPatientLocation(previousReferral.getPatientLocation());
        nextReferral.setPatientLatitude(previousReferral.getPatientLatitude());
        nextReferral.setPatientLongitude(previousReferral.getPatientLongitude());
        nextReferral.setAmbulanceEtaMinutes(nextHospitalDto.getTravelTimeMinutes());

        // Alternative referrals also start with an allowed status.
        nextReferral.setReferralStatus("Pending");

        EmergencyReferral saved = referralRepository.save(nextReferral);

        historyRepository.save(new ReferralStatusHistory(
                saved,
                previousReferral.getReferralStatus(),
                "Pending",
                "Hospital ID "
                        + previousReferral.getHospital().getHospitalId()
                        + " rejected. Rerouted to "
                        + nextHospital.getHospitalName(),
                "ROUTING_ENGINE"
        ));

        return mapToDto(saved);
    }

    /**
     * 4. Retrieves all referrals ordered by most recent.
     */
    @Transactional(readOnly = true)
    public List<ReferralResponseDto> getAllReferrals() {
        return referralRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * 5. Retrieves a referral by its ID.
     */
    @Transactional(readOnly = true)
    public ReferralResponseDto getReferralById(String referralIdStr) {

        Integer id = parseId(referralIdStr);

        EmergencyReferral referral = referralRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Referral not found with ID: " + referralIdStr));

        return mapToDto(referral);
    }

    private Integer parseId(String idStr) {

        if (idStr == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        String clean = idStr.trim();

        if (clean.toUpperCase().startsWith("CR-")) {
            clean = clean.substring(3);
        }

        try {
            return Integer.parseInt(clean);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid referral ID: " + idStr);
        }
    }

    private ReferralResponseDto mapToDto(EmergencyReferral r) {

        ReferralResponseDto dto = new ReferralResponseDto();

        dto.setId("CR-" + r.getReferralId());
        dto.setReferralId(r.getReferralId());
        dto.setStatus(r.getReferralStatus());
        dto.setCondition(r.getMedicalCondition());
        dto.setUrgency(r.getEmergencyUrgency());
        dto.setSpecialist(r.getRequiredSpecialist());
        dto.setIcuRequired(r.getIcuRequired());
        dto.setSpecialEquipmentRequired(r.getSpecialEquipmentRequired());
        dto.setAmbulanceEtaMinutes(r.getAmbulanceEtaMinutes());
        dto.setRejectionReason(r.getRejectionReason());

        if (r.getCreatedAt() != null) {
            dto.setCreatedAt(
                    r.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        if (r.getHospital() != null) {

            Hospital h = r.getHospital();

            ReferralResponseDto.HospitalSummary hs =
                    new ReferralResponseDto.HospitalSummary();

            hs.setId(h.getHospitalId());
            hs.setName(h.getHospitalName());
            hs.setAddress(h.getAddress()
                    + (h.getCity() != null ? ", " + h.getCity() : ""));
            hs.setPhone(h.getPhone());
            hs.setBeds(h.getAvailableIcuBeds());
            hs.setStatus(h.getHospitalStatus());

            hs.setSpecialties(h.getSpecialities().stream()
                    .filter(s -> Boolean.TRUE.equals(s.getIsAvailable()))
                    .map(HospitalSpeciality::getSpecialityName)
                    .collect(Collectors.toList()));

            dto.setHospital(hs);
        }

        if (r.getPatient() != null) {

            Patient p = r.getPatient();

            ReferralResponseDto.PatientSummary ps =
                    new ReferralResponseDto.PatientSummary();

            ps.setId(p.getPatientId());
            ps.setName(p.getPatientName());
            ps.setAge(p.getAge());
            ps.setGender(p.getGender());
            ps.setPhone(p.getPhone());
            ps.setLocation(p.getPatientLocation());

            dto.setPatient(ps);
        }

        return dto;
    }
}