package com.auction.clearanceservice.service;

import com.auction.clearanceservice.entity.ClearanceRecord;
import com.auction.clearanceservice.repository.ClearanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class ClearanceService {
    private final ClearanceRepository repository;

    public ClearanceService(ClearanceRepository repository) { this.repository = repository; }

    public ClearanceRecord clearAuction(Long auctionId, Map<String, Object> result) {
        ClearanceRecord record = repository.findByAuctionId(auctionId).orElse(new ClearanceRecord());
        record.setAuctionId(auctionId);
        Object bidder = result.get("winningBidder");
        Object amount = result.get("winningAmount");
        record.setWinningBidder(bidder == null ? null : bidder.toString());
        record.setWinningAmount(amount == null ? null : Double.valueOf(amount.toString()));
        record.setOutcome(record.getWinningBidder() == null ? "NO_BID" : "AWARDED");
        record.setClearedAt(LocalDateTime.now());
        return repository.save(record);
    }

    public ClearanceRecord getByAuctionId(Long auctionId) {
        return repository.findByAuctionId(auctionId).orElse(null);
    }
}
