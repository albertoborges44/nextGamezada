package com.nextgamezada.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class RestApiClient {

    private static final String STEAM_APP_LIST_API =
            "https://partner.steam-api.com/IStoreService/GetAppList/v1/";
    private static final String GAME_DETAIL_STEAM_API =
            "https://store.steampowered.com/api/appdetails?appids=";
    private static final int MAX_RESULTS_PER_PAGE = 50_000;

    private final HttpClient client;
    private final String steamApiKey;

    @Autowired
    public RestApiClient(@Value("${steam.api.key}") String steamApiKey) {
        this(steamApiKey, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build());
    }

    RestApiClient(String steamApiKey, HttpClient client) {
        this.steamApiKey = steamApiKey;
        this.client = client;
    }

    public HttpResponse<String> getSteamGamesPage(long lastAppId)
            throws IOException, InterruptedException {
        return send(buildSteamGamesPageRequest(lastAppId));
    }

    public HttpResponse<String> getDetailsAboutSteamGame(long gameId)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GAME_DETAIL_STEAM_API + gameId))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        return send(request);
    }

    HttpRequest buildSteamGamesPageRequest(long lastAppId) {
        if (steamApiKey == null || steamApiKey.isBlank()) {
            throw new IllegalStateException(
                    "Steam Web API key is not configured. Set the steam_api_key environment variable.");
        }

        String inputJson = """
                {"include_games":true,"include_dlc":false,"max_results":%d,"last_appid":%d}
                """.formatted(MAX_RESULTS_PER_PAGE, lastAppId).trim();
        String encodedInput = URLEncoder.encode(inputJson, StandardCharsets.UTF_8);
        URI uri = URI.create(STEAM_APP_LIST_API + "?input_json=" + encodedInput);

        return HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("x-webapi-key", steamApiKey)
                .GET()
                .build();
    }

    private HttpResponse<String> send(HttpRequest request)
            throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Steam API returned HTTP " + response.statusCode());
        }

        return response;
    }
}
