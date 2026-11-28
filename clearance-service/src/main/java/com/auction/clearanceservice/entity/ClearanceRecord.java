package com.auction.clearanceservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="clearance_records")
public class ClearanceRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=false)
    private Long auctionId;
    private String winningBidder;
    private Double winningAmount;
    private String outcome;
    private LocalDateTime clearedAt;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getAuctionId(){return auctionId;} public void setAuctionId(Long auctionId){this.auctionId=auctionId;}
    public String getWinningBidder(){return winningBidder;} public void setWinningBidder(String winningBidder){this.winningBidder=winningBidder;}
    public Double getWinningAmount(){return winningAmount;} public void setWinningAmount(Double winningAmount){this.winningAmount=winningAmount;}
    public String getOutcome(){return outcome;} public void setOutcome(String outcome){this.outcome=outcome;}
    public LocalDateTime getClearedAt(){return clearedAt;} public void setClearedAt(LocalDateTime clearedAt){this.clearedAt=clearedAt;}
}
