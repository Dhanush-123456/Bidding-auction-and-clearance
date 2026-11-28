package com.auction.biddingservice.service;

import com.auction.biddingservice.dto.BidRequest;
import com.auction.biddingservice.entity.Bid;
import com.auction.biddingservice.repository.BidRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    private final BidRepository bidRepository;

    public BidService(BidRepository bidRepository) {
        this.bidRepository = bidRepository;
    }

    public Bid placeBid(BidRequest request) {

        List<Bid> existingBids =
                bidRepository.findByAuctionIdOrderByAmountDesc(
                        request.getAuctionId()
                );

        if (!existingBids.isEmpty()) {

            Double highestBid =
                    existingBids.get(0).getAmount();

            if (request.getAmount() <= highestBid) {
                throw new RuntimeException(
                        "Bid must be higher than current highest bid"
                );
            }
        }

        Bid bid = new Bid();

        bid.setAuctionId(request.getAuctionId());
        bid.setBidderUsername(request.getBidderUsername());
        bid.setAmount(request.getAmount());
        bid.setTimestamp(LocalDateTime.now());

        return bidRepository.save(bid);
    }

    public List<Bid> getBidsByAuction(Long auctionId) {

        return bidRepository
                .findByAuctionIdOrderByAmountDesc(auctionId);
    }
}