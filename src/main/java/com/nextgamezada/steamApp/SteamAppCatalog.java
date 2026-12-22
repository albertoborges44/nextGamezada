package com.nextgamezada.steamApp;

import com.google.gson.Gson;
import com.nextgamezada.utils.RestApiClient;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class SteamAppCatalog {

    private static final Duration CACHE_DURATION = Duration.ofHours(6);

    private final RestApiClient restApiClient;
    private final Gson gson;
    private volatile CatalogSnapshot snapshot = CatalogSnapshot.empty();

    public SteamAppCatalog(RestApiClient restApiClient) {
        this.restApiClient = restApiClient;
        this.gson = new Gson();
    }

    public List<SteamApp> findMatches(String gameName, int maximumResults)
            throws IOException, InterruptedException {
        if (gameName == null || gameName.isBlank() || maximumResults <= 0) {
            return List.of();
        }

        ensureCatalogLoaded();
        String normalizedName = normalize(gameName);
        CatalogSnapshot currentSnapshot = snapshot;
        List<SteamApp> exactMatches = currentSnapshot.appsByName()
                .getOrDefault(normalizedName, List.of());

        if (!exactMatches.isEmpty()) {
            return exactMatches.stream().limit(maximumResults).toList();
        }

        return currentSnapshot.apps().stream()
                .filter(app -> app.getName() != null
                        && normalize(app.getName()).contains(normalizedName))
                .limit(maximumResults)
                .toList();
    }

    private void ensureCatalogLoaded() throws IOException, InterruptedException {
        if (!isStale(snapshot)) {
            return;
        }

        refreshCatalogIfStale();
    }

    private synchronized void refreshCatalogIfStale() throws IOException, InterruptedException {
        if (!isStale(snapshot)) {
            return;
        }

        List<SteamApp> downloadedApps = downloadAllApps();
        snapshot = new CatalogSnapshot(
                List.copyOf(downloadedApps),
                buildNameIndex(downloadedApps),
                Instant.now());
    }

    private List<SteamApp> downloadAllApps() throws IOException, InterruptedException {
        List<SteamApp> downloadedApps = new ArrayList<>();
        long lastAppId = 0;

        while (true) {
            HttpResponse<String> response = restApiClient.getSteamGamesPage(lastAppId);
            SteamAppListResult result = gson.fromJson(response.body(), SteamAppListResult.class);
            SteamAppListResponse page = result == null ? null : result.getResponse();

            if (page == null) {
                throw new IOException("Steam app-list response did not contain a response object");
            }

            List<SteamApp> pageApps = page.getApps() == null ? List.of() : page.getApps();
            downloadedApps.addAll(pageApps);

            if (!page.isHaveMoreResults()) {
                return downloadedApps;
            }

            long nextAppId = page.getLastAppId();
            if (nextAppId <= lastAppId && !pageApps.isEmpty()) {
                nextAppId = pageApps.get(pageApps.size() - 1).getAppid();
            }

            if (nextAppId <= lastAppId) {
                throw new IOException("Steam app-list pagination did not advance");
            }

            lastAppId = nextAppId;
        }
    }

    private Map<String, List<SteamApp>> buildNameIndex(List<SteamApp> apps) {
        Map<String, List<SteamApp>> mutableIndex = new HashMap<>();

        for (SteamApp app : apps) {
            if (app.getName() != null && !app.getName().isBlank()) {
                mutableIndex.computeIfAbsent(normalize(app.getName()), ignored -> new ArrayList<>())
                        .add(app);
            }
        }

        Map<String, List<SteamApp>> immutableIndex = new HashMap<>();
        mutableIndex.forEach((name, matchingApps) ->
                immutableIndex.put(name, List.copyOf(matchingApps)));
        return Map.copyOf(immutableIndex);
    }

    private boolean isStale(CatalogSnapshot currentSnapshot) {
        return currentSnapshot.loadedAt().plus(CACHE_DURATION).isBefore(Instant.now());
    }

    private String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    private record CatalogSnapshot(
            List<SteamApp> apps,
            Map<String, List<SteamApp>> appsByName,
            Instant loadedAt) {

        private static CatalogSnapshot empty() {
            return new CatalogSnapshot(List.of(), Map.of(), Instant.EPOCH);
        }
    }
}
