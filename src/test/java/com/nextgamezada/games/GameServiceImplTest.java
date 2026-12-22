package com.nextgamezada.games;

import com.nextgamezada.steamApp.SteamApp;
import com.nextgamezada.steamApp.SteamAppCatalog;
import com.nextgamezada.steamApp.SteamAppDetails;
import com.nextgamezada.utils.RestApiClient;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameServiceImplTest {

    @Test
    void searchesCatalogAndParsesAppDetailsByAppId() throws Exception {
        GameDAO gameDAO = mock(GameDAO.class);
        RestApiClient restApiClient = mock(RestApiClient.class);
        SteamAppCatalog catalog = mock(SteamAppCatalog.class);
        GameServiceImpl service = new GameServiceImpl(gameDAO, restApiClient, catalog);
        SteamApp portal = new SteamApp(400L, "Portal");
        when(catalog.findMatches("Portal", 20)).thenReturn(List.of(portal));
        HttpResponse<String> detailsResponse = response("""
                {
                  "400": {
                    "success": true,
                    "data": {"type": "game", "name": "Portal"}
                  }
                }
                """);
        when(restApiClient.getDetailsAboutSteamGame(400L)).thenReturn(detailsResponse);

        List<SteamAppDetails> results = service.searchGameInSteamLibrary("Portal");

        assertEquals(1, results.size());
        assertEquals("Portal", results.get(0).getData().getName());
    }

    @Test
    void ignoresUnsuccessfulDetailResponseWithoutData() throws Exception {
        GameDAO gameDAO = mock(GameDAO.class);
        RestApiClient restApiClient = mock(RestApiClient.class);
        SteamAppCatalog catalog = mock(SteamAppCatalog.class);
        GameServiceImpl service = new GameServiceImpl(gameDAO, restApiClient, catalog);
        SteamApp unavailableApp = new SteamApp(999L, "Unavailable");
        when(catalog.findMatches("Unavailable", 20)).thenReturn(List.of(unavailableApp));
        HttpResponse<String> detailsResponse = response("""
                {"999": {"success": false}}
                """);
        when(restApiClient.getDetailsAboutSteamGame(999L)).thenReturn(detailsResponse);

        List<SteamAppDetails> results = service.searchGameInSteamLibrary("Unavailable");

        assertTrue(results.isEmpty());
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> response(String body) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn(body);
        return response;
    }
}
