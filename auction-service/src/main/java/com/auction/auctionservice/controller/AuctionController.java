package com.auction.auctionservice.controller;

import java.util.List;
import java.net.URI;

import jakarta.validation.Valid;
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
            @Valid @RequestBody AuctionRequest request) {

        Auction auction = auctionService.createAuction(request);
        return ResponseEntity.created(URI.create("/api/auctions/" + auction.getId()))
                .body(auction);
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

        return ResponseEntity.ok(auctionService.getAuctionById(id));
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
            @Valid @RequestBody AuctionRequest request) {

        return ResponseEntity.ok(auctionService.updateAuction(id, request));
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