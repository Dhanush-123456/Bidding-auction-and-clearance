package com.auction.biddingservice.controller;

import com.auction.biddingservice.dto.BidRequest;
import com.auction.biddingservice.entity.Bid;
import com.auction.biddingservice.service.BidService;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class RealtimeBidController {

    private final BidService bidService;

    public RealtimeBidController(BidService bidService) {
        this.bidService = bidService;
    }

    @MessageMapping("/bid")
    @SendTo("/topic/bids")
    public Bid placeRealtimeBid(BidRequest request) {

        return bidService.placeBid(request);
    }
}