package com.nextgamezada.steamApp;

import com.nextgamezada.utils.RestApiClient;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SteamAppCatalogTest {

    @Test
    void downloadsAllPagesOnceAndSearchesCachedApps() throws Exception {
        RestApiClient restApiClient = mock(RestApiClient.class);
        HttpResponse<String> firstPage = response("""
                {
                  "response": {
                    "apps": [
                      {"appid": 1, "name": "Portal"},
                      {"appid": 2, "name": "Portal 2"}
                    ],
                    "have_more_results": true,
                    "last_appid": 2
                  }
                }
                """);
        HttpResponse<String> secondPage = response("""
                {
                  "response": {
                    "apps": [
                      {"appid": 3, "name": "Deep Rock Galactic"}
                    ],
                    "have_more_results": false,
                    "last_appid": 3
                  }
                }
                """);
        when(restApiClient.getSteamGamesPage(0)).thenReturn(firstPage);
        when(restApiClient.getSteamGamesPage(2)).thenReturn(secondPage);
        SteamAppCatalog catalog = new SteamAppCatalog(restApiClient);

        List<SteamApp> exactMatches = catalog.findMatches("PORTAL", 20);
        List<SteamApp> partialMatches = catalog.findMatches("rock", 20);

        assertEquals(List.of(1L), exactMatches.stream().map(SteamApp::getAppid).toList());
        assertEquals(List.of(3L), partialMatches.stream().map(SteamApp::getAppid).toList());
        verify(restApiClient).getSteamGamesPage(0);
        verify(restApiClient).getSteamGamesPage(2);
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> response(String body) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn(body);
        return response;
    }
}
