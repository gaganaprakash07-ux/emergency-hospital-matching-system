package com.careroute.service;

import com.careroute.dto.HospitalResponseDto;
import com.careroute.entity.Hospital;
import com.careroute.entity.HospitalSpeciality;
import com.careroute.repository.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    public HospitalService(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    @Transactional(readOnly = true)
    public List<HospitalResponseDto> getAllHospitals() {
        return hospitalRepository.findAllWithDetails().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HospitalResponseDto getHospitalById(Integer id) {
        return hospitalRepository.findByIdWithDetails(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found with ID: " + id));
    }

    @Transactional
    public HospitalResponseDto updateIcuBeds(Integer id, Integer availableBeds) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found with ID: " + id));

        if (availableBeds < 0 || (hospital.getTotalIcuBeds() != null && availableBeds > hospital.getTotalIcuBeds())) {
            throw new IllegalArgumentException("Available ICU beds must be between 0 and total ICU beds (" + hospital.getTotalIcuBeds() + ")");
        }

        hospital.setAvailableIcuBeds(availableBeds);
        Hospital saved = hospitalRepository.save(hospital);
        return mapToDto(saved);
    }

    public HospitalResponseDto mapToDto(Hospital h) {
        List<String> specialities = h.getSpecialities().stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsAvailable()))
                .map(HospitalSpeciality::getSpecialityName)
                .collect(Collectors.toList());

        HospitalResponseDto dto = new HospitalResponseDto();
        dto.setId(h.getHospitalId());
        dto.setName(h.getHospitalName());
        dto.setAddress(h.getAddress() + (h.getCity() != null ? ", " + h.getCity() : ""));
        dto.setCity(h.getCity());
        dto.setState(h.getState());
        dto.setPincode(h.getPincode());
        dto.setPhone(h.getPhone());
        dto.setLat(h.getLatitude());
        dto.setLng(h.getLongitude());
        dto.setBeds(h.getAvailableIcuBeds());
        dto.setTotalIcuBeds(h.getTotalIcuBeds());
        dto.setSpecialties(specialities);
        dto.setDoctorAvailable("Listed".equalsIgnoreCase(h.getDoctorStatus()));
        dto.setDoctorStatus(h.getDoctorStatus());
        dto.setEquipment("Listed".equalsIgnoreCase(h.getEquipmentStatus()));
        dto.setEquipmentStatus(h.getEquipmentStatus());
        dto.setStatus(h.getHospitalStatus());
        return dto;
    }
}