package com.auction.auctionservice.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auction.auctionservice.dto.AuctionRequest;
import com.auction.auctionservice.entity.Auction;
import com.auction.auctionservice.service.AuctionService;

@RestController
@RequestMapping("/api/auctions")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping
    public ResponseEntity<Auction> createAuction(
            @RequestBody AuctionRequest request) {

        return ResponseEntity.ok(
                auctionService.createAuction(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<Auction>> getAllAuctions() {

        return ResponseEntity.ok(
                auctionService.getAllAuctions()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Auction> getAuctionById(
            @PathVariable Long id) {

        Auction auction = auctionService.getAuctionById(id);

        if (auction == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(auction);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Auction>> getActiveAuctions() {

        return ResponseEntity.ok(
                auctionService.getActiveAuctions()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Auction> updateAuction(
            @PathVariable Long id,
            @RequestBody AuctionRequest request) {

        Auction auction = auctionService.updateAuction(id, request);

        if (auction == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(auction);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuction(
            @PathVariable Long id) {

        boolean deleted = auctionService.deleteAuction(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}