package com.nextgamezada.utils;

import org.junit.jupiter.api.Test;

import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RestApiClientTest {

    @Test
    void buildsPaginatedRequestWithApiKeyHeader() {
        RestApiClient client = new RestApiClient("secret-key", mock(HttpClient.class));

        HttpRequest request = client.buildSteamGamesPageRequest(1234L);

        assertEquals("secret-key", request.headers().firstValue("x-webapi-key").orElseThrow());
        assertEquals("partner.steam-api.com", request.uri().getHost());
        assertEquals("/IStoreService/GetAppList/v1/", request.uri().getPath());

        String encodedInput = request.uri().getRawQuery().substring("input_json=".length());
        String inputJson = URLDecoder.decode(encodedInput, StandardCharsets.UTF_8);
        assertTrue(inputJson.contains("\"include_games\":true"));
        assertTrue(inputJson.contains("\"max_results\":50000"));
        assertTrue(inputJson.contains("\"last_appid\":1234"));
    }

    @Test
    void rejectsMissingApiKeyBeforeSendingRequest() {
        RestApiClient client = new RestApiClient(" ", mock(HttpClient.class));

        assertThrows(IllegalStateException.class, () -> client.buildSteamGamesPageRequest(0));
    }
}
