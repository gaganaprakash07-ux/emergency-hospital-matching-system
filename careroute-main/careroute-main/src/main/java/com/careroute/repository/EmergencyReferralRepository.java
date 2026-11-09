package com.careroute.repository;

import com.careroute.entity.EmergencyReferral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmergencyReferralRepository extends JpaRepository<EmergencyReferral, Integer> {
    List<EmergencyReferral> findAllByOrderByCreatedAtDesc();
    List<EmergencyReferral> findByReferralStatus(String referralStatus);
    List<EmergencyReferral> findByHospitalHospitalId(Integer hospitalId);
}