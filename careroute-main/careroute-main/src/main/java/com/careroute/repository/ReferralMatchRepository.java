package com.careroute.repository;

import com.careroute.entity.ReferralMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralMatchRepository extends JpaRepository<ReferralMatch, Integer> {
    List<ReferralMatch> findByReferralReferralIdOrderByMatchRankAsc(Integer referralId);
}
