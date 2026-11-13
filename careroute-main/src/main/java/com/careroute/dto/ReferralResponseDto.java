package com.careroute.dto;

import java.util.List;

public class ReferralResponseDto {

    private String id;
    private Integer referralId;
    private HospitalSummary hospital;
    private PatientSummary patient;
    private String status;
    private String condition;
    private String urgency;
    private String specialist;
    private Boolean icuRequired;
    private Boolean specialEquipmentRequired;
    private Integer ambulanceEtaMinutes;
    private String rejectionReason;
    private String createdAt;

    public static class HospitalSummary {
        private Integer id;
        private String name;
        private String address;
        private String phone;
        private List<String> specialties;
        private Integer beds;
        private String status;

        public HospitalSummary() {}
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public List<String> getSpecialties() { return specialties; }
        public void setSpecialties(List<String> specialties) { this.specialties = specialties; }
        public Integer getBeds() { return beds; }
        public void setBeds(Integer beds) { this.beds = beds; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class PatientSummary {
        private Integer id;
        private String name;
        private Integer age;
        private String gender;
        private String phone;
        private String location;

        public PatientSummary() {}
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
    }

    public ReferralResponseDto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getReferralId() { return referralId; }
    public void setReferralId(Integer referralId) { this.referralId = referralId; this.id = "CR-" + referralId; }
    public HospitalSummary getHospital() { return hospital; }
    public void setHospital(HospitalSummary hospital) { this.hospital = hospital; }
    public PatientSummary getPatient() { return patient; }
    public void setPatient(PatientSummary patient) { this.patient = patient; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }
    public String getSpecialist() { return specialist; }
    public void setSpecialist(String specialist) { this.specialist = specialist; }
    public Boolean getIcuRequired() { return icuRequired; }
    public void setIcuRequired(Boolean icuRequired) { this.icuRequired = icuRequired; }
    public Boolean getSpecialEquipmentRequired() { return specialEquipmentRequired; }
    public void setSpecialEquipmentRequired(Boolean specialEquipmentRequired) { this.specialEquipmentRequired = specialEquipmentRequired; }
    public Integer getAmbulanceEtaMinutes() { return ambulanceEtaMinutes; }
    public void setAmbulanceEtaMinutes(Integer ambulanceEtaMinutes) { this.ambulanceEtaMinutes = ambulanceEtaMinutes; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}