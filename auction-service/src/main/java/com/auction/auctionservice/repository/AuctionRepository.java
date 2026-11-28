package com.auction.auctionservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auction.auctionservice.entity.Auction;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findByStatus(String status);
}