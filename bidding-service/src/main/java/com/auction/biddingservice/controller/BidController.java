package com.auction.biddingservice.controller;

import com.auction.biddingservice.dto.BidRequest;
import com.auction.biddingservice.entity.Bid;
import com.auction.biddingservice.service.BidService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping
    public ResponseEntity<Bid> placeBid(
            @RequestBody BidRequest request) {

        return ResponseEntity.ok(
                bidService.placeBid(request)
        );
    }

    @GetMapping("/{auctionId}")
    public ResponseEntity<List<Bid>> getBids(
            @PathVariable Long auctionId) {

        return ResponseEntity.ok(
                bidService.getBidsByAuction(auctionId)
        );
    }
}