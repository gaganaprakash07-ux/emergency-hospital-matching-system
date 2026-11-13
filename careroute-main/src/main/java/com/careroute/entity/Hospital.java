package com.careroute.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hospitals")
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hospital_id")
    private Integer hospitalId;

    @Column(name = "hospital_name", nullable = false, unique = true, length = 150)
    private String hospitalName;

    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "state", nullable = false, length = 100)
    private String state;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "total_icu_beds")
    private Integer totalIcuBeds = 0;

    @Column(name = "available_icu_beds")
    private Integer availableIcuBeds = 0;

    @Column(name = "doctor_status", length = 20)
    private String doctorStatus = "Not Listed";

    @Column(name = "equipment_status", length = 20)
    private String equipmentStatus = "Not Listed";

    @Column(name = "hospital_status", length = 20)
    private String hospitalStatus = "Available";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("hospital")
    private List<HospitalSpeciality> specialities = new ArrayList<>();

    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("hospital")
    private List<Doctor> doctors = new ArrayList<>();

    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("hospital")
    private List<HospitalEquipment> equipmentList = new ArrayList<>();

    public Hospital() {}

    // Getters and Setters
    public Integer getHospitalId() { return hospitalId; }
    public void setHospitalId(Integer hospitalId) { this.hospitalId = hospitalId; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Integer getTotalIcuBeds() { return totalIcuBeds; }
    public void setTotalIcuBeds(Integer totalIcuBeds) { this.totalIcuBeds = totalIcuBeds; }
    public Integer getAvailableIcuBeds() { return availableIcuBeds; }
    public void setAvailableIcuBeds(Integer availableIcuBeds) { this.availableIcuBeds = availableIcuBeds; }
    public String getDoctorStatus() { return doctorStatus; }
    public void setDoctorStatus(String doctorStatus) { this.doctorStatus = doctorStatus; }
    public String getEquipmentStatus() { return equipmentStatus; }
    public void setEquipmentStatus(String equipmentStatus) { this.equipmentStatus = equipmentStatus; }
    public String getHospitalStatus() { return hospitalStatus; }
    public void setHospitalStatus(String hospitalStatus) { this.hospitalStatus = hospitalStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<HospitalSpeciality> getSpecialities() { return specialities; }
    public void setSpecialities(List<HospitalSpeciality> specialities) { this.specialities = specialities; }
    public List<Doctor> getDoctors() { return doctors; }
    public void setDoctors(List<Doctor> doctors) { this.doctors = doctors; }
    public List<HospitalEquipment> getEquipmentList() { return equipmentList; }
    public void setEquipmentList(List<HospitalEquipment> equipmentList) { this.equipmentList = equipmentList; }
}