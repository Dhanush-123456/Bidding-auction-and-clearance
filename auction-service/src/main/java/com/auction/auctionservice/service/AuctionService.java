package com.auction.auctionservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.auction.auctionservice.dto.AuctionRequest;
import com.auction.auctionservice.entity.Auction;
import com.auction.auctionservice.repository.AuctionRepository;

@Service
public class AuctionService {

    private final AuctionRepository auctionRepository;

    public AuctionService(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    public Auction createAuction(AuctionRequest request) {

        Auction auction = new Auction();

        auction.setProductName(request.getProductName());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setSellerId(request.getSellerId());

        if (auction.getStartTime() == null) {
            auction.setStartTime(LocalDateTime.now());
        }

        auction.setStatus("ACTIVE");

        return auctionRepository.save(auction);
    }

    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    public Auction getAuctionById(Long id) {
        return auctionRepository.findById(id).orElse(null);
    }

    public List<Auction> getActiveAuctions() {
        return auctionRepository.findByStatus("ACTIVE");
    }

    public Auction updateAuction(Long id, AuctionRequest request) {

        Auction auction = auctionRepository.findById(id).orElse(null);

        if (auction == null) {
            return null;
        }

        auction.setProductName(request.getProductName());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setSellerId(request.getSellerId());

        return auctionRepository.save(auction);
    }

    public boolean deleteAuction(Long id) {

        if (!auctionRepository.existsById(id)) {
            return false;
        }

        auctionRepository.deleteById(id);
        return true;
    }
}