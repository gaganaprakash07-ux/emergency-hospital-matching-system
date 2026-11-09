package com.careroute.service;

import com.careroute.entity.EmergencyReferral;
import com.careroute.entity.Patient;
import com.careroute.exception.ResourceNotFoundException;
import com.careroute.repository.EmergencyReferralRepository;
import com.careroute.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final EmergencyReferralRepository referralRepository;

    public PatientService(PatientRepository patientRepository, EmergencyReferralRepository referralRepository) {
        this.patientRepository = patientRepository;
        this.referralRepository = referralRepository;
    }

    @Transactional
    public Patient registerOrUpdatePatient(Patient patientData) {
        if (patientData.getPhone() != null && !patientData.getPhone().trim().isEmpty()) {
            Optional<Patient> existing = patientRepository.findByPhone(patientData.getPhone().trim());
            if (existing.isPresent()) {
                Patient patient = existing.get();
                if (patientData.getPatientName() != null) patient.setPatientName(patientData.getPatientName());
                if (patientData.getAge() != null) patient.setAge(patientData.getAge());
                if (patientData.getGender() != null) patient.setGender(patientData.getGender());
                if (patientData.getPatientLocation() != null) patient.setPatientLocation(patientData.getPatientLocation());
                return patientRepository.save(patient);
            }
        }
        return patientRepository.save(patientData);
    }

    @Transactional(readOnly = true)
    public Patient getPatientById(Integer patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));
    }

    @Transactional(readOnly = true)
    public Optional<Patient> findByPhone(String phone) {
        return patientRepository.findByPhone(phone != null ? phone.trim() : "");
    }

    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<EmergencyReferral> getPatientReferrals(Integer patientId) {
        return referralRepository.findAll().stream()
                .filter(r -> r.getPatient() != null && patientId.equals(r.getPatient().getPatientId()))
                .collect(Collectors.toList());
    }
}