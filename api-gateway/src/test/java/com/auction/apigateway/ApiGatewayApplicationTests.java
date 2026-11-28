package com.auction.apigateway;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Set;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayApplicationTests {

    private static final String TEST_SECRET =
            "test-only-signing-key-not-for-production-0123456789";

    @Autowired
    private RouteLocator routeLocator;

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
    }

    @Test
    void apiRoutesRequireJwt() {
        webTestClient().get()
                .uri("/api/auctions")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void rejectsInvalidBearerToken() {
        webTestClient().get()
                .uri("/api/auctions")
                .headers(headers -> headers.setBearerAuth("not-a-jwt"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void permitsAuthenticationEndpointsWithoutToken() {
        webTestClient().post()
                .uri("/api/auth/login")
                .exchange()
                .expectStatus().value(status ->
                        assertNotEquals(HttpStatus.UNAUTHORIZED.value(), status));
    }

    @Test
    void validJwtIsAcceptedBeforeLoadBalancedRouting() {
        String token = createToken();

        webTestClient().get()
                .uri("/api/auctions")
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void businessRoutesUseEurekaLoadBalancing() {
        Set<String> loadBalancedRouteIds = routeLocator.getRoutes()
                .filter(route -> "lb".equals(route.getUri().getScheme()))
                .map(route -> route.getId())
                .collectList()
                .block()
                .stream()
                .collect(java.util.stream.Collectors.toSet());

        assertTrue(loadBalancedRouteIds.containsAll(Set.of(
                "auth-service",
                "auction-service",
                "bidding-service",
                "clearance-service")), "Load-balanced routes were: "
                        + routeLocator.getRoutes()
                                .map(route -> route.getId() + "=" + route.getUri())
                                .collectList()
                                .block());
    }

    private String createToken() {
        byte[] key = TEST_SECRET.getBytes(StandardCharsets.UTF_8);
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("review-user")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .claim("role", "BUYER")
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims)).getTokenValue();
    }

    private WebTestClient webTestClient() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

}
