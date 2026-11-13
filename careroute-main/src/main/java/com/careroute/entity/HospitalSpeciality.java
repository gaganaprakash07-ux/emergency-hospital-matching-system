package com.careroute.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "hospital_specialities", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"hospital_id", "speciality_name"})
})
public class HospitalSpeciality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "speciality_id")
    private Integer specialityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", nullable = false)
    @JsonIgnore
    private Hospital hospital;

    @Column(name = "speciality_name", nullable = false, length = 100)
    private String specialityName;

    @Column(name = "is_available")
    private Boolean isAvailable = true;

    public HospitalSpeciality() {}

    public HospitalSpeciality(Hospital hospital, String specialityName, Boolean isAvailable) {
        this.hospital = hospital;
        this.specialityName = specialityName;
        this.isAvailable = isAvailable;
    }

    public Integer getSpecialityId() { return specialityId; }
    public void setSpecialityId(Integer specialityId) { this.specialityId = specialityId; }
    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }
    public String getSpecialityName() { return specialityName; }
    public void setSpecialityName(String specialityName) { this.specialityName = specialityName; }
    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
}
