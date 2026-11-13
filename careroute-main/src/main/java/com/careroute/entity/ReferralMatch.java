package com.careroute.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "referral_matches", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"referral_id", "hospital_id"})
})
public class ReferralMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "match_id")
    private Integer matchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_id", nullable = false)
    private EmergencyReferral referral;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @Column(name = "match_percentage", nullable = false)
    private Integer matchPercentage;

    @Column(name = "match_rank")
    private Integer matchRank;

    @Column(name = "distance_km")
    private Double distanceKm;

    @Column(name = "travel_time_minutes")
    private Integer travelTimeMinutes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public ReferralMatch() {}

    public ReferralMatch(EmergencyReferral referral, Hospital hospital, Integer matchPercentage,
                         Integer matchRank, Double distanceKm, Integer travelTimeMinutes) {
        this.referral = referral;
        this.hospital = hospital;
        this.matchPercentage = matchPercentage;
        this.matchRank = matchRank;
        this.distanceKm = distanceKm;
        this.travelTimeMinutes = travelTimeMinutes;
    }

    // Getters and Setters
    public Integer getMatchId() { return matchId; }
    public void setMatchId(Integer matchId) { this.matchId = matchId; }
    public EmergencyReferral getReferral() { return referral; }
    public void setReferral(EmergencyReferral referral) { this.referral = referral; }
    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }
    public Integer getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Integer matchPercentage) { this.matchPercentage = matchPercentage; }
    public Integer getMatchRank() { return matchRank; }
    public void setMatchRank(Integer matchRank) { this.matchRank = matchRank; }
    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
    public Integer getTravelTimeMinutes() { return travelTimeMinutes; }
    public void setTravelTimeMinutes(Integer travelTimeMinutes) { this.travelTimeMinutes = travelTimeMinutes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}