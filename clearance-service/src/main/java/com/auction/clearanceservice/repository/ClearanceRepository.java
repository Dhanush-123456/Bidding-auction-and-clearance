package com.auction.clearanceservice.repository;

import com.auction.clearanceservice.entity.ClearanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClearanceRepository extends JpaRepository<ClearanceRecord, Long> {
    Optional<ClearanceRecord> findByAuctionId(Long auctionId);
}
