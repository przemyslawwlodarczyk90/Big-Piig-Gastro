package com.example.projektsklep.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class OpenAiClientTest {
    private static final String BASE_URL = "https://example.com/v1";
    private static final String COMPLETIONS = BASE_URL + "/chat/completions";

    private final RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

    @Test
    void sendsChatRequestAndReturnsMessageContent() {
        server.expect(requestTo(COMPLETIONS))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andExpect(content().json("""
                        {"model":"demo-model","max_completion_tokens":20,"messages":[{"role":"user","content":"lista"}]}
                        """))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"role":"assistant","content":"Piec"}}],"new_field":"ignored"}
                        """, MediaType.APPLICATION_JSON));

        assertEquals("Piec", client(" test-token ").complete("lista"));
        server.verify();
    }

    @Test
    void emptyAnswerAndHttpErrorsAreReportedAsFailures() {
        server.expect(requestTo(COMPLETIONS))
                .andRespond(withSuccess("{\"choices\":[]}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(COMPLETIONS)).andRespond(withStatus(HttpStatus.NO_CONTENT));
        server.expect(requestTo(COMPLETIONS)).andRespond(withUnauthorizedRequest());

        var client = client("key");
        assertThrows(IllegalStateException.class, () -> client.complete("lista"));
        assertThrows(IllegalStateException.class, () -> client.complete("lista"));
        assertThrows(HttpClientErrorException.Unauthorized.class, () -> client.complete("lista"));
        server.verify();
    }

    @Test
    void missingKeyFailsWithoutCallingTheApi() {
        assertThrows(IllegalStateException.class, () -> client(null).complete("lista"));
        server.verify();
    }

    private OpenAiClient client(String key) {
        return new OpenAiClient(builder, key, "demo-model", 20);
    }
}
