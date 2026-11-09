package com.careroute.dto;

public class MatchRequestDto {

    private String patientName;
    private Integer age;
    private String gender;
    private String phone;
    private String condition;
    private String urgency;
    private String specialist;
    private String icu;        // "Yes", "No", "Unknown"
    private String equipment;  // "Required", "Not required", "Unknown"
    private String location;
    private CoordinatesDto patientLocation; // { lat, lng } from browser geolocation

    public static class CoordinatesDto {
        private Double lat;
        private Double lng;

        public CoordinatesDto() {}
        public CoordinatesDto(Double lat, Double lng) {
            this.lat = lat;
            this.lng = lng;
        }
        public Double getLat() { return lat; }
        public void setLat(Double lat) { this.lat = lat; }
        public Double getLng() { return lng; }
        public void setLng(Double lng) { this.lng = lng; }
    }

    public MatchRequestDto() {}

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }
    public String getSpecialist() { return specialist; }
    public void setSpecialist(String specialist) { this.specialist = specialist; }
    public String getIcu() { return icu; }
    public void setIcu(String icu) { this.icu = icu; }
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public CoordinatesDto getPatientLocation() { return patientLocation; }
    public void setPatientLocation(CoordinatesDto patientLocation) { this.patientLocation = patientLocation; }

    public boolean isIcuRequired() { return "Yes".equalsIgnoreCase(icu); }
    public boolean isEquipmentRequired() { return "Required".equalsIgnoreCase(equipment); }
}