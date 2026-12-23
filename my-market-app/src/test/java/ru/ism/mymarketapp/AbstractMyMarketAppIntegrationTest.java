package ru.ism.mymarketapp;

import com.redis.testcontainers.RedisContainer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

@SpringBootTest
public abstract class AbstractMyMarketAppIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15");
    private static final RedisContainer REDIS =
            new RedisContainer(DockerImageName.parse("redis:7.4.2-bookworm"));
    private static final HttpServer AUTHORIZATION_SERVER = startAuthorizationServer();

    static {
        POSTGRES.start();
        REDIS.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            AUTHORIZATION_SERVER.stop(0);
            REDIS.stop();
            POSTGRES.stop();
        }));
    }

    @DynamicPropertySource
    static void registerTestServices(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> POSTGRES.getJdbcUrl().replaceFirst("^jdbc:", "r2dbc:"));
        registry.add("spring.r2dbc.username", POSTGRES::getUsername);
        registry.add("spring.r2dbc.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", REDIS::getFirstMappedPort);
        registry.add("spring.security.oauth2.client.provider.server.issuer-uri",
                () -> "http://localhost:" + AUTHORIZATION_SERVER.getAddress().getPort());
    }

    private static HttpServer startAuthorizationServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            String issuer = "http://localhost:" + server.getAddress().getPort();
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
            server.createContext("/.well-known/openid-configuration",
                    exchange -> respond(exchange, metadata));
            server.createContext("/oauth/token", exchange -> respond(exchange,
                    "{\"access_token\":\"test-access-token\",\"token_type\":\"Bearer\",\"expires_in\":300}"));
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not start mock authorization server", exception);
        }
    }

    private static void respond(HttpExchange exchange, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
