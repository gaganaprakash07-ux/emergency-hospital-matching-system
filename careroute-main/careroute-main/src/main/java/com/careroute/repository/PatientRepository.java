package com.careroute.repository;

import com.careroute.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {
    // Enables looking up patient records by contact phone number
    Optional<Patient> findByPhone(String phone);
}
