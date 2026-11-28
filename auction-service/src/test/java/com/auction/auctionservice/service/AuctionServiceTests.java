package com.auction.auctionservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.auction.auctionservice.dto.AuctionRequest;
import com.auction.auctionservice.entity.Auction;
import com.auction.auctionservice.repository.AuctionRepository;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTests {

    @Mock
    private AuctionRepository auctionRepository;

    @InjectMocks
    private AuctionService auctionService;

    @Test
    void createAuctionDefaultsStartTimeAndSetsActiveStatus() {
        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Auction auction = auctionService.createAuction(validRequest());

        assertNotNull(auction.getStartTime());
        assertEquals("ACTIVE", auction.getStatus());
        assertEquals("Camera", auction.getProductName());
        verify(auctionRepository).save(any(Auction.class));
    }

    @Test
    void createAuctionRejectsEndTimeBeforeStartTime() {
        AuctionRequest request = validRequest();
        request.setStartTime(LocalDateTime.now().plusHours(2));
        request.setEndTime(LocalDateTime.now().plusHours(1));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> auctionService.createAuction(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void getAuctionByIdReturnsNotFoundWhenMissing() {
        when(auctionRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> auctionService.getAuctionById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateAuctionChangesExistingAuction() {
        Auction existing = new Auction();
        existing.setId(5L);
        existing.setStartTime(LocalDateTime.now());
        when(auctionRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuctionRequest request = validRequest();
        request.setProductName("Updated camera");
        Auction updated = auctionService.updateAuction(5L, request);

        assertEquals("Updated camera", updated.getProductName());
        assertEquals(5L, updated.getId());
    }

    @Test
    void deleteAuctionOnlyDeletesExistingAuction() {
        when(auctionRepository.existsById(5L)).thenReturn(true);

        auctionService.deleteAuction(5L);

        verify(auctionRepository).deleteById(5L);
    }

    private AuctionRequest validRequest() {
        AuctionRequest request = new AuctionRequest();
        request.setProductName("Camera");
        request.setDescription("Vintage camera");
        request.setStartingPrice(100.0);
        request.setEndTime(LocalDateTime.now().plusHours(1));
        request.setSellerId(1L);
        return request;
    }
}
