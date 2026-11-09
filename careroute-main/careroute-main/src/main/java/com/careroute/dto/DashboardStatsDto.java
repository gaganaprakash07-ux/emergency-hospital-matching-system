package com.careroute.dto;

public class DashboardStatsDto {

    private long totalHospitals;
    private long availableHospitals;
    private long totalIcuBeds;
    private long availableIcuBeds;
    private long totalReferrals;
    private long pendingReferrals;
    private long acceptedReferrals;
    private long rejectedReferrals;
    private double hospitalAvailabilityRate;

    public DashboardStatsDto() {}

    public long getTotalHospitals() { return totalHospitals; }
    public void setTotalHospitals(long totalHospitals) { this.totalHospitals = totalHospitals; }
    public long getAvailableHospitals() { return availableHospitals; }
    public void setAvailableHospitals(long availableHospitals) { this.availableHospitals = availableHospitals; }
    public long getTotalIcuBeds() { return totalIcuBeds; }
    public void setTotalIcuBeds(long totalIcuBeds) { this.totalIcuBeds = totalIcuBeds; }
    public long getAvailableIcuBeds() { return availableIcuBeds; }
    public void setAvailableIcuBeds(long availableIcuBeds) { this.availableIcuBeds = availableIcuBeds; }
    public long getTotalReferrals() { return totalReferrals; }
    public void setTotalReferrals(long totalReferrals) { this.totalReferrals = totalReferrals; }
    public long getPendingReferrals() { return pendingReferrals; }
    public void setPendingReferrals(long pendingReferrals) { this.pendingReferrals = pendingReferrals; }
    public long getAcceptedReferrals() { return acceptedReferrals; }
    public void setAcceptedReferrals(long acceptedReferrals) { this.acceptedReferrals = acceptedReferrals; }
    public long getRejectedReferrals() { return rejectedReferrals; }
    public void setRejectedReferrals(long rejectedReferrals) { this.rejectedReferrals = rejectedReferrals; }
    public double getHospitalAvailabilityRate() { return hospitalAvailabilityRate; }
    public void setHospitalAvailabilityRate(double hospitalAvailabilityRate) { this.hospitalAvailabilityRate = hospitalAvailabilityRate; }
}