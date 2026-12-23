package ru.ism.mymarketapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MyMarketAppApplicationTests extends AbstractMyMarketAppIntegrationTest {

    @Autowired
    private ReactiveClientRegistrationRepository clientRegistrations;

    @Test
    void contextLoads() {
        assertNotNull(clientRegistrations.findByRegistrationId("server").block());
    }
}
