package com.careroute.repository;

import com.careroute.entity.HospitalSpeciality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalSpecialityRepository extends JpaRepository<HospitalSpeciality, Integer> {
    List<HospitalSpeciality> findByHospitalHospitalId(Integer hospitalId);
    List<HospitalSpeciality> findBySpecialityNameIgnoreCaseAndIsAvailableTrue(String specialityName);
}