package com.careroute.repository;

import com.careroute.entity.ReferralStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralStatusHistoryRepository extends JpaRepository<ReferralStatusHistory, Long> {
    List<ReferralStatusHistory> findByReferralReferralIdOrderByChangedAtAsc(Integer referralId);
}