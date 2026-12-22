package com.nextgamezada.games;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nextgamezada.steamApp.SteamApp;
import com.nextgamezada.steamApp.SteamAppCatalog;
import com.nextgamezada.steamApp.SteamAppDetails;
import com.nextgamezada.utils.RestApiClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class GameServiceImpl implements GameService{

    private static final int MAXIMUM_STEAM_SEARCH_RESULTS = 20;

    private final GameDAO dao;

    Gson gson = new Gson();

    private final RestApiClient restApiClient;

    private final SteamAppCatalog steamAppCatalog;

    public GameServiceImpl(
            GameDAO dao,
            RestApiClient restApiClient,
            SteamAppCatalog steamAppCatalog) {
        this.dao = dao;
        this.restApiClient = restApiClient;
        this.steamAppCatalog = steamAppCatalog;
    }

    @Override
    public Game findByName(String name) {
        return dao.findByName(name);
    }

    @Override
    public List<Game> findByAll() {
        return dao.findAll();
    }

    @Override
    public void createGame(String name, BigDecimal price, String genre) {
        dao.createGame(name, price, genre);
    }

    public Long editGame(Game game) {
        return dao.editGame(game);
    }

    @Override
    public Long deletePool(List<Long> ids) {
        return dao.deletePool(ids);
    }

    @Override
    public List<SteamAppDetails> searchGameInSteamLibrary(String gameName) throws IOException, InterruptedException {
        List<SteamAppDetails> listSteamAppDetails = new ArrayList<>();
        List<SteamApp> matchingApps = steamAppCatalog.findMatches(
                gameName, MAXIMUM_STEAM_SEARCH_RESULTS);

        for (SteamApp matchingApp : matchingApps) {
            SteamAppDetails steamAppDetails = getSteamAppDetailsFromGameId(matchingApp.getAppid());

            if(Objects.nonNull(steamAppDetails)) {
                listSteamAppDetails.add(steamAppDetails);
            }
        }

        return listSteamAppDetails;
    }

    private BigDecimal sanitizeCurrencyPriceFromSteamApp(String stringPrice) {
        return new BigDecimal(stringPrice.replace("R$", "").trim().replace(",", "."));
    }

    private SteamAppDetails getSteamAppDetailsFromGameId(long steamAppId)
            throws IOException, InterruptedException {

        try {
            HttpResponse<String> gameDetails = restApiClient.getDetailsAboutSteamGame(steamAppId);
            JsonElement responseJson = JsonParser.parseString(gameDetails.body());

            if (!responseJson.isJsonObject()) {
                return null;
            }

            JsonObject responseObject = responseJson.getAsJsonObject();
            JsonElement appDetailsJson = responseObject.get(String.valueOf(steamAppId));

            if (appDetailsJson == null || !appDetailsJson.isJsonObject()) {
                return null;
            }

            SteamAppDetails steamAppDetails = gson.fromJson(appDetailsJson, SteamAppDetails.class);

            if(validateIfSteamAppIsGameOrDlc(steamAppDetails)) {
                return steamAppDetails;
            }

            return null;

        } catch (RuntimeException e) {
            throw new RuntimeException("Error trying to extract game details: ", e);
        }

    }

    private boolean validateIfSteamAppIsGameOrDlc(SteamAppDetails steamAppDetails) {
        if (steamAppDetails == null
                || !steamAppDetails.isSuccess()
                || steamAppDetails.getData() == null
                || steamAppDetails.getData().getType() == null) {
            return false;
        }

        String appType = steamAppDetails.getData().getType();
        return appType.equals("game") || appType.equals("dlc");
    }
}
