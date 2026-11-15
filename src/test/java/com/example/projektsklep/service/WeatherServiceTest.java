package com.example.projektsklep.service;

import com.example.projektsklep.exception.InvalidCityException;
import com.example.projektsklep.exception.WeatherServiceUnavailableException;
import com.example.projektsklep.model.entities.adress.Address;
import com.example.projektsklep.model.entities.user.User;
import com.example.projektsklep.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class WeatherServiceTest {
    private static final String URL = "https://example.com/weather";
    private static final String WEATHER = """
            {"name":"Łódź","main":{"temp":12.34,"humidity":60},"weather":[{"description":"pochmurnie"}]}
            """;

    private final UserRepository users = mock(UserRepository.class);
    private final WeatherService service = new WeatherService(users);
    private MockRestServiceServer server;

    @BeforeEach
    void configureClient() {
        ReflectionTestUtils.setField(service, "apiKey", "key");
        ReflectionTestUtils.setField(service, "apiUrl", URL);
        var rest = (RestTemplate) ReflectionTestUtils.getField(service, "restTemplate");
        server = MockRestServiceServer.bindTo(rest).build();
    }

    @Test
    void encodesCityAndFormatsAnswer() {
        server.expect(queryParam("q", "%C5%81%C3%B3d%C5%BA%26appid%3Datak%20%7Bx%7D"))
                .andExpect(queryParam("appid", "key"))
                .andRespond(withSuccess(WEATHER, MediaType.APPLICATION_JSON));

        String text = service.getWeatherData("Łódź&appid=atak {x}", null).orElseThrow();
        assertTrue(text.contains("Miasto: Łódź"));
        assertTrue(text.contains("Opis: pochmurnie"));
        server.verify();
    }

    @Test
    void unknownCityIsReportedAsInvalidCity() {
        server.expect(queryParam("q", "Xyz")).andRespond(withResourceNotFound());

        assertThrows(InvalidCityException.class, () -> service.getWeatherForCity("Xyz"));
        server.verify();
    }

    @Test
    void badKeyServerErrorAndMalformedAnswerMeanServiceUnavailable() {
        server.expect(queryParam("q", "Warszawa")).andRespond(withUnauthorizedRequest());
        server.expect(queryParam("q", "Warszawa")).andRespond(withServerError());
        server.expect(queryParam("q", "Warszawa")).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        for (int request = 0; request < 3; request++) {
            assertThrows(WeatherServiceUnavailableException.class, () -> service.getWeatherForCity("Warszawa"));
        }
        server.verify();
    }

    @Test
    void missingKeyMeansServiceUnavailable() {
        ReflectionTestUtils.setField(service, "apiKey", "");

        assertThrows(WeatherServiceUnavailableException.class, () -> service.getWeatherForCity("Warszawa"));
        server.verify();
    }

    @Test
    void usesProfileAddressWhenNoCityWasEntered() {
        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(User.builder()
                .address(new Address(null, "Przykładowa", "Warszawa", "00-001", "Polska"))
                .build()));
        server.expect(queryParam("q", "Warszawa")).andRespond(withSuccess(WEATHER, MediaType.APPLICATION_JSON));

        assertTrue(service.getWeatherData(" ", () -> "user@example.com").orElseThrow().contains("pochmurnie"));
        server.verify();
    }

    @Test
    void handlesMissingCityAndProfileAddress() {
        assertTrue(service.getWeatherData(null, null).isEmpty());
        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(User.builder().build()));

        assertEquals("Nie można znaleźć danych o pogodzie dla Twojej lokalizacji.",
                service.getWeatherData(null, () -> "user@example.com").orElseThrow());
        server.verify();
    }
}
