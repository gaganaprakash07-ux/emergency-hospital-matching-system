package com.careroute.service;

import com.careroute.dto.DashboardStatsDto;
import com.careroute.entity.EmergencyReferral;
import com.careroute.entity.Hospital;
import com.careroute.repository.EmergencyReferralRepository;
import com.careroute.repository.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final HospitalRepository hospitalRepository;
    private final EmergencyReferralRepository referralRepository;

    public DashboardService(HospitalRepository hospitalRepository, EmergencyReferralRepository referralRepository) {
        this.hospitalRepository = hospitalRepository;
        this.referralRepository = referralRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getLiveStats() {
        List<Hospital> hospitals = hospitalRepository.findAll();
        List<EmergencyReferral> referrals = referralRepository.findAll();

        long totalHospitals = hospitals.size();
        long availableHospitals = hospitals.stream()
                .filter(h -> "Available".equalsIgnoreCase(h.getHospitalStatus()))
                .count();

        long totalBeds = hospitals.stream()
                .mapToLong(h -> h.getTotalIcuBeds() != null ? h.getTotalIcuBeds() : 0)
                .sum();

        long availableBeds = hospitals.stream()
                .mapToLong(h -> h.getAvailableIcuBeds() != null ? h.getAvailableIcuBeds() : 0)
                .sum();

        long totalReferrals = referrals.size();
        long pending = referrals.stream()
                .filter(r -> r.getReferralStatus() != null && r.getReferralStatus().toLowerCase().contains("pending"))
                .count();

        long accepted = referrals.stream()
                .filter(r -> r.getReferralStatus() != null && r.getReferralStatus().toLowerCase().contains("accepted"))
                .count();

        long rejected = referrals.stream()
                .filter(r -> r.getReferralStatus() != null && r.getReferralStatus().toLowerCase().contains("rejected"))
                .count();

        double availRate = totalHospitals > 0
                ? Math.round(((double) availableHospitals / totalHospitals * 100.0) * 10.0) / 10.0
                : 0.0;

        DashboardStatsDto dto = new DashboardStatsDto();
        dto.setTotalHospitals(totalHospitals);
        dto.setAvailableHospitals(availableHospitals);
        dto.setTotalIcuBeds(totalBeds);
        dto.setAvailableIcuBeds(availableBeds);
        dto.setTotalReferrals(totalReferrals);
        dto.setPendingReferrals(pending);
        dto.setAcceptedReferrals(accepted);
        dto.setRejectedReferrals(rejected);
        dto.setHospitalAvailabilityRate(availRate);

        return dto;
    }
}
