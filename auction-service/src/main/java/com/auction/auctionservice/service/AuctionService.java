package com.auction.auctionservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
        LocalDateTime startTime = request.getStartTime() == null
                ? LocalDateTime.now()
                : request.getStartTime();
        validateAuctionWindow(startTime, request.getEndTime());

        Auction auction = new Auction();

        auction.setProductName(request.getProductName());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setSellerId(request.getSellerId());

        auction.setStartTime(startTime);
        auction.setStatus("ACTIVE");

        return auctionRepository.save(auction);
    }

    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    public Auction getAuctionById(Long id) {
        return auctionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Auction not found"));
    }

    public List<Auction> getActiveAuctions() {
        return auctionRepository.findByStatus("ACTIVE");
    }

    public Auction updateAuction(Long id, AuctionRequest request) {

        Auction auction = getAuctionById(id);
        LocalDateTime startTime = request.getStartTime() == null
                ? auction.getStartTime()
                : request.getStartTime();
        validateAuctionWindow(startTime, request.getEndTime());

        auction.setProductName(request.getProductName());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setStartTime(startTime);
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

    private void validateAuctionWindow(LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime == null || !endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Auction end time must be after its start time");
        }
    }
}