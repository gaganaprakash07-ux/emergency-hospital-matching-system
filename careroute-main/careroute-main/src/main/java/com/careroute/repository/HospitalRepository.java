package com.careroute.repository;

import com.careroute.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Integer> {

    @Query("SELECT DISTINCT h FROM Hospital h LEFT JOIN FETCH h.specialities LEFT JOIN FETCH h.equipmentList")
    List<Hospital> findAllWithDetails();

    @Query("SELECT DISTINCT h FROM Hospital h LEFT JOIN FETCH h.specialities LEFT JOIN FETCH h.equipmentList LEFT JOIN FETCH h.doctors WHERE h.hospitalId = :id")
    Optional<Hospital> findByIdWithDetails(Integer id);

    List<Hospital> findByHospitalStatusIn(List<String> statuses);

    Optional<Hospital> findByHospitalName(String hospitalName);
}