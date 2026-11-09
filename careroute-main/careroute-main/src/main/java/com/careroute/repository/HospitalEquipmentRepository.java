package com.careroute.repository;

import com.careroute.entity.HospitalEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalEquipmentRepository extends JpaRepository<HospitalEquipment, Integer> {
    List<HospitalEquipment> findByHospitalHospitalId(Integer hospitalId);
}
