package com.auction.biddingservice.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class WebSocketJwtChannelInterceptorTests {

    private final JwtDecoder decoder = token -> Jwt.withTokenValue(token)
            .header("alg", "HS256")
            .subject("review-user")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
            .build();
    private final WebSocketJwtChannelInterceptor interceptor =
            new WebSocketJwtChannelInterceptor(decoder);

    @Test
    void requiresBearerTokenOnStompConnect() {
        Message<?> connect = connectMessage(null);

        assertThrows(AccessDeniedException.class,
                () -> interceptor.preSend(connect, channel()));
    }

    @Test
    void attachesJwtPrincipalToStompSession() {
        Message<?> connect = connectMessage("Bearer signed-token");

        Message<?> authenticated = interceptor.preSend(connect, channel());

        assertEquals("review-user",
                StompHeaderAccessor.wrap(authenticated).getUser().getName());
    }

    private Message<?> connectMessage(String authorization) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        if (authorization != null) {
            accessor.addNativeHeader("Authorization", authorization);
        }
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    private MessageChannel channel() {
        return (message, timeout) -> true;
    }
}
