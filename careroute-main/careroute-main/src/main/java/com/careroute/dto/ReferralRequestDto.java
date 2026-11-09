package com.careroute.dto;

public class ReferralRequestDto {

    private String patientName;
    private Integer age;
    private String gender;
    private String phone;
    private String location;
    private Double patientLatitude;
    private Double patientLongitude;
    private Integer hospitalId;
    private String condition;
    private String urgency;
    private String specialist;
    private Boolean icuRequired;
    private Boolean specialEquipmentRequired;
    private Integer ambulanceEtaMinutes;

    public ReferralRequestDto() {}

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getPatientLatitude() { return patientLatitude; }
    public void setPatientLatitude(Double patientLatitude) { this.patientLatitude = patientLatitude; }
    public Double getPatientLongitude() { return patientLongitude; }
    public void setPatientLongitude(Double patientLongitude) { this.patientLongitude = patientLongitude; }
    public Integer getHospitalId() { return hospitalId; }
    public void setHospitalId(Integer hospitalId) { this.hospitalId = hospitalId; }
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
}