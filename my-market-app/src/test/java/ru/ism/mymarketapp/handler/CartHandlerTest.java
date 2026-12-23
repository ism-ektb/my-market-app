package ru.ism.mymarketapp.handler;

import com.redis.testcontainers.RedisContainer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.r2dbc.R2dbcConnectionDetails;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.config.ItemsRouter;
import ru.ism.mymarketapp.module.dto.out.CartFullOutDto;
import ru.ism.mymarketapp.service.CartItemService;
import ru.ism.mymarketapp.service.CartService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.Mockito.*;

@WebFluxTest(controllers = {CartHandler.class, ItemsRouter.class})
class CartHandlerTest {

    @Autowired
    private WebTestClient client;
    @MockitoBean
    private CartService cartService;
    @MockitoBean
    private CartItemService cartItemService;
    @MockitoBean
    private ItemHandler itemHandler;
    @MockitoBean
    private OrderHandler orderHandler;

    @Container
    @ServiceConnection(type = {R2dbcConnectionDetails.class})
    static PostgreSQLContainer<?> postgreSQLContainer =
            new PostgreSQLContainer<>("postgres:15");

    @Container
    @ServiceConnection
    static final RedisContainer redisContainer =
            new RedisContainer(DockerImageName.parse("redis:7.4.2-bookworm"));

    private static HttpServer authorizationServer;

    @DynamicPropertySource
    static void registerAuthorizationServerIssuer(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.client.provider.server.issuer-uri",
                CartHandlerTest::startAuthorizationServer);
    }

    private static String startAuthorizationServer() {
        if (authorizationServer == null) {
            try {
                authorizationServer = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            } catch (IOException exception) {
                throw new IllegalStateException("Could not start mock authorization server", exception);
            }

            String issuer = "http://localhost:" + authorizationServer.getAddress().getPort();
            String metadata = """
                    {
                      "issuer":"%s",
                      "authorization_endpoint":"%s/oauth/authorize",
                      "token_endpoint":"%s/oauth/token",
                      "jwks_uri":"%s/oauth/jwks",
                      "response_types_supported":["code"],
                      "subject_types_supported":["public"],
                      "id_token_signing_alg_values_supported":["RS256"],
                      "grant_types_supported":["client_credentials"],
                      "token_endpoint_auth_methods_supported":["client_secret_basic","client_secret_post"]
                    }
                    """.formatted(issuer, issuer, issuer, issuer);
            authorizationServer.createContext("/.well-known/openid-configuration",
                    exchange -> respond(exchange, metadata));
            authorizationServer.createContext("/oauth/token", exchange -> respond(exchange,
                    "{\"access_token\":\"test-access-token\",\"token_type\":\"Bearer\",\"expires_in\":300}"));
            authorizationServer.start();
        }

        return "http://localhost:" + authorizationServer.getAddress().getPort();
    }

    private static void respond(HttpExchange exchange, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    @AfterAll
    static void stopAuthorizationServer() {
        if (authorizationServer != null) {
            authorizationServer.stop(0);
        }
    }

    @Test
    @WithMockUser
    void getCart() {
        when(cartService.getItemInCartFull()).thenReturn(Mono.just(new CartFullOutDto(List.of(), 2, true, true)));
        client.get().uri("/cart/items")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @WithMockUser
    void changeItemInCart() {
        when(cartService.getItemInCartFull()).thenReturn(Mono.just(new CartFullOutDto(List.of(), 2, true, true)));
        when(cartItemService.changeItemInCart(anyLong(), any())).thenReturn(Mono.empty());
        client.get().uri("/cart/items?id=1&action=PLUS")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void getCart_anonymous() {
        when(cartService.getItemInCartFull()).thenReturn(Mono.just(new CartFullOutDto(List.of(), 2, true, true)));
        client.get().uri("/cart/items")
                .exchange()
                .expectStatus().is3xxRedirection();
        verify(cartService, never()).getItemInCartFull();
    }

    @Test
    void changeItemInCart_anonymous() {
        when(cartService.getItemInCartFull()).thenReturn(Mono.just(new CartFullOutDto(List.of(), 2, true, true)));
        when(cartItemService.changeItemInCart(anyLong(), any())).thenReturn(Mono.empty());
        client.get().uri("/cart/items?id=1&action=PLUS")
                .exchange()
                .expectStatus().is3xxRedirection();
        verify(cartService, never()).getItemInCartFull();
        verify(cartItemService, never()).changeItemInCart(anyLong(), any());
    }
}