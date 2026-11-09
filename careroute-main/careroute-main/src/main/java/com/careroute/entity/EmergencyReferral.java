package com.careroute.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_referrals")
public class EmergencyReferral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "referral_id")
    private Integer referralId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    @Column(name = "medical_condition", nullable = false, length = 150)
    private String medicalCondition;

    @Column(name = "emergency_urgency", nullable = false, length = 30)
    private String emergencyUrgency;

    @Column(name = "required_specialist", nullable = false, length = 100)
    private String requiredSpecialist;

    @Column(name = "icu_required")
    private Boolean icuRequired = false;

    @Column(name = "special_equipment_required")
    private Boolean specialEquipmentRequired = false;

    @Column(name = "patient_location", nullable = false, columnDefinition = "TEXT")
    private String patientLocation;

    @Column(name = "patient_latitude")
    private Double patientLatitude;

    @Column(name = "patient_longitude")
    private Double patientLongitude;

    @Column(name = "ambulance_eta_minutes")
    private Integer ambulanceEtaMinutes;

    @Column(name = "referral_status", length = 50)
    private String referralStatus = "Pending";

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public EmergencyReferral() {}

    // Getters and Setters
    public Integer getReferralId() { return referralId; }
    public void setReferralId(Integer referralId) { this.referralId = referralId; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }
    public String getMedicalCondition() { return medicalCondition; }
    public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; }
    public String getEmergencyUrgency() { return emergencyUrgency; }
    public void setEmergencyUrgency(String emergencyUrgency) { this.emergencyUrgency = emergencyUrgency; }
    public String getRequiredSpecialist() { return requiredSpecialist; }
    public void setRequiredSpecialist(String requiredSpecialist) { this.requiredSpecialist = requiredSpecialist; }
    public Boolean getIcuRequired() { return icuRequired; }
    public void setIcuRequired(Boolean icuRequired) { this.icuRequired = icuRequired; }
    public Boolean getSpecialEquipmentRequired() { return specialEquipmentRequired; }
    public void setSpecialEquipmentRequired(Boolean specialEquipmentRequired) { this.specialEquipmentRequired = specialEquipmentRequired; }
    public String getPatientLocation() { return patientLocation; }
    public void setPatientLocation(String patientLocation) { this.patientLocation = patientLocation; }
    public Double getPatientLatitude() { return patientLatitude; }
    public void setPatientLatitude(Double patientLatitude) { this.patientLatitude = patientLatitude; }
    public Double getPatientLongitude() { return patientLongitude; }
    public void setPatientLongitude(Double patientLongitude) { this.patientLongitude = patientLongitude; }
    public Integer getAmbulanceEtaMinutes() { return ambulanceEtaMinutes; }
    public void setAmbulanceEtaMinutes(Integer ambulanceEtaMinutes) { this.ambulanceEtaMinutes = ambulanceEtaMinutes; }
    public String getReferralStatus() { return referralStatus; }
    public void setReferralStatus(String referralStatus) { this.referralStatus = referralStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
