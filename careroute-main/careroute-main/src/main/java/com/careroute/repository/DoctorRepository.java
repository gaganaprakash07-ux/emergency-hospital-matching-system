package com.careroute.repository;

import com.careroute.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
    List<Doctor> findByHospitalHospitalId(Integer hospitalId);
    List<Doctor> findBySpecialityNameIgnoreCaseAndAvailabilityStatus(String specialityName, String status);
}
