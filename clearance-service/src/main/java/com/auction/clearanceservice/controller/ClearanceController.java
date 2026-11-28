package com.auction.clearanceservice.controller;

import com.auction.clearanceservice.entity.ClearanceRecord;
import com.auction.clearanceservice.service.ClearanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/clearance")
public class ClearanceController {
    private final ClearanceService service;

    public ClearanceController(ClearanceService service) { this.service = service; }

    @PostMapping("/{auctionId}")
    public ResponseEntity<ClearanceRecord> clearAuction(@PathVariable Long auctionId,
                                                        @RequestBody(required=false) Map<String, Object> result) {
        return ResponseEntity.ok(service.clearAuction(auctionId, result == null ? Map.of() : result));
    }

    @GetMapping("/{auctionId}")
    public ResponseEntity<ClearanceRecord> getClearance(@PathVariable Long auctionId) {
        ClearanceRecord record = service.getByAuctionId(auctionId);
        return record == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(record);
    }
}
