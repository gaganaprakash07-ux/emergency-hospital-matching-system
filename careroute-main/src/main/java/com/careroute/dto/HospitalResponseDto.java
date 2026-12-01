package com.careroute.dto;

import java.util.ArrayList;
import java.util.List;

public class HospitalResponseDto {

    private Integer id;
    private Integer hospitalId;
    private String name;
    private String hospitalName;
    private String address;
    private String city;
    private String state;
    private String phone;
    private String pincode;
    private Double lat;
    private Double lng;
    private Integer beds;
    private Integer availableIcuBeds;
    private Integer totalIcuBeds;
    private List<String> specialties = new ArrayList<>();
    private Boolean doctorAvailable;
    private String doctorStatus;
    private Boolean equipment;
    private String equipmentStatus;
    private String status;
    private String hospitalStatus;
    private Integer score;
    private Integer matchPercentage;
    private Double distance;
    private Double distanceKm;
    private Integer travelTimeMinutes;
    private Integer rank;
    private List<String> matchReasons = new ArrayList<>();
    private Boolean isSuitable = true;
    private String unsuitableReason;

    // AI Prediction metadata
    private Boolean isAiPredicted = false;
    private Double aiConfidence;
    private List<String> aiFeatureBreakdown = new ArrayList<>();

    public HospitalResponseDto() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; this.hospitalId = id; }
    public Integer getHospitalId() { return hospitalId; }
    public void setHospitalId(Integer hospitalId) { this.hospitalId = hospitalId; this.id = hospitalId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; this.hospitalName = name; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; this.name = hospitalName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public Integer getBeds() { return beds; }
    public void setBeds(Integer beds) { this.beds = beds; this.availableIcuBeds = beds; }
    public Integer getAvailableIcuBeds() { return availableIcuBeds; }
    public void setAvailableIcuBeds(Integer availableIcuBeds) { this.availableIcuBeds = availableIcuBeds; this.beds = availableIcuBeds; }
    public Integer getTotalIcuBeds() { return totalIcuBeds; }
    public void setTotalIcuBeds(Integer totalIcuBeds) { this.totalIcuBeds = totalIcuBeds; }
    public List<String> getSpecialties() { return specialties; }
    public void setSpecialties(List<String> specialties) { this.specialties = specialties; }
    public Boolean getDoctorAvailable() { return doctorAvailable; }
    public void setDoctorAvailable(Boolean doctorAvailable) { this.doctorAvailable = doctorAvailable; }
    public String getDoctorStatus() { return doctorStatus; }
    public void setDoctorStatus(String doctorStatus) { this.doctorStatus = doctorStatus; }
    public Boolean getEquipment() { return equipment; }
    public void setEquipment(Boolean equipment) { this.equipment = equipment; }
    public String getEquipmentStatus() { return equipmentStatus; }
    public void setEquipmentStatus(String equipmentStatus) { this.equipmentStatus = equipmentStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; this.hospitalStatus = status; }
    public String getHospitalStatus() { return hospitalStatus; }
    public void setHospitalStatus(String hospitalStatus) { this.hospitalStatus = hospitalStatus; this.status = hospitalStatus; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; this.matchPercentage = score; }
    public Integer getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Integer matchPercentage) { this.matchPercentage = matchPercentage; this.score = matchPercentage; }
    public Double getDistance() { return distance; }
    public void setDistance(Double distance) { this.distance = distance; this.distanceKm = distance; }
    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; this.distance = distanceKm; }
    public Integer getTravelTimeMinutes() { return travelTimeMinutes; }
    public void setTravelTimeMinutes(Integer travelTimeMinutes) { this.travelTimeMinutes = travelTimeMinutes; }
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public List<String> getMatchReasons() { return matchReasons; }
    public void setMatchReasons(List<String> matchReasons) { this.matchReasons = matchReasons; }
    public Boolean getIsSuitable() { return isSuitable; }
    public void setIsSuitable(Boolean isSuitable) { this.isSuitable = isSuitable; }
    public String getUnsuitableReason() { return unsuitableReason; }
    public void setUnsuitableReason(String unsuitableReason) { this.unsuitableReason = unsuitableReason; }
    public Boolean getIsAiPredicted() { return isAiPredicted; }
    public void setIsAiPredicted(Boolean isAiPredicted) { this.isAiPredicted = isAiPredicted; }
    public Double getAiConfidence() { return aiConfidence; }
    public void setAiConfidence(Double aiConfidence) { this.aiConfidence = aiConfidence; }
    public List<String> getAiFeatureBreakdown() { return aiFeatureBreakdown; }
    public void setAiFeatureBreakdown(List<String> aiFeatureBreakdown) { this.aiFeatureBreakdown = aiFeatureBreakdown; }
}