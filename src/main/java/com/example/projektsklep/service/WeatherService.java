package com.example.projektsklep.service;

import com.example.projektsklep.exception.InvalidCityException;
import com.example.projektsklep.exception.WeatherServiceUnavailableException;
import com.example.projektsklep.model.repository.UserRepository;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Duration;
import java.util.Optional;

@Service
public class WeatherService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);

    @Value("${weather.api.key:}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    public WeatherService(UserRepository userRepository) {
        this.userRepository = userRepository;
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.restTemplate = new RestTemplate(requestFactory);
        // Odpowiedz bez nagłówka charset też ma zachować polskie znaki.
        this.restTemplate.getMessageConverters().addFirst(new StringHttpMessageConverter(StandardCharsets.UTF_8));
    }

    public Optional<String> getWeatherData(String city, Principal principal) {
        if (city != null && !city.isBlank()) {
            return Optional.ofNullable(getWeatherForCity(city));
        } else if (principal != null) {
            return Optional.ofNullable(getDefaultWeather(principal.getName()));
        }
        return Optional.empty();
    }

    public String getWeatherForCity(String city) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new WeatherServiceUnavailableException("Brak klucza WEATHER_API_KEY");
        }
        URI uri = UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("q", "{city}")
                .queryParam("appid", "{key}")
                .queryParam("units", "metric")
                .queryParam("lang", "pl")
                .build(city, apiKey);
        try {
            return formatWeatherData(restTemplate.getForObject(uri, String.class));
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.BadRequest e) {
            throw new InvalidCityException("Weather information not available for the city: " + city);
        } catch (RestClientException | JSONException e) {
            // Sam typ wyjatku: tresc moglaby zawierac adres z kluczem API.
            logger.warn("Serwis pogodowy niedostepny: {}", e.getClass().getSimpleName());
            throw new WeatherServiceUnavailableException("Serwis pogodowy niedostepny");
        }
    }

    public String getDefaultWeather(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .flatMap(user -> Optional.ofNullable(user.getAddress()))
                .map(address -> getWeatherForCity(address.getCity()))
                .orElse("Nie można znaleźć danych o pogodzie dla Twojej lokalizacji.");
    }

    private String formatWeatherData(String jsonData) {
        JSONObject jsonObject = new JSONObject(jsonData);
        String city = jsonObject.getString("name");
        JSONObject main = jsonObject.getJSONObject("main");
        double temp = main.getDouble("temp");
        int humidity = main.getInt("humidity");
        JSONObject weather = jsonObject.getJSONArray("weather").getJSONObject(0);
        String description = weather.getString("description");
        return String.format("Miasto: %s%nTemperatura: %.1f°C%nWilgotność: %d%%%nOpis: %s",
                city, temp, humidity, description);
    }
}
