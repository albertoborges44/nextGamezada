package com.nextgamezada.games;

import com.nextgamezada.exception.NextGamezadaErrorBody;
import com.nextgamezada.steamApp.SteamAppDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping(value = "/getAll")
    @CrossOrigin
    public ResponseEntity<List<Game>> getAllGames() {
        List<Game> gamesList = gameService.findByAll();
        if (gamesList.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(gamesList, HttpStatus.OK);
    }

    @GetMapping(value = "/game/{name}")
    public ResponseEntity<?> getByName(@PathVariable("name") String name) throws URISyntaxException, IOException, InterruptedException {
        Game game = gameService.findByName(name);
        if(Objects.isNull(game)) {
            List<SteamAppDetails> steamAppDetailsList = gameService.searchGameInSteamLibrary(name);

            if(Objects.nonNull(steamAppDetailsList) && steamAppDetailsList.isEmpty()) {
                return new ResponseEntity<>(new NextGamezadaErrorBody(
                        "Game with name " + name + " not found", HttpStatus.NOT_FOUND.value()),
                        HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<List<SteamAppDetails>>(steamAppDetailsList, HttpStatus.OK);
        }

        return new ResponseEntity<Game>(game, HttpStatus.OK);
    }

    @PostMapping(value = "/game")
    public void createGame(@RequestParam String name, @RequestParam BigDecimal price, @RequestParam String genre) {
        gameService.createGame(name, price, genre);
    }

    @PutMapping(value = "game")
    public ResponseEntity editGame(@RequestBody Game game) {
        Long row = gameService.editGame(game);
        if(Objects.isNull(row)) {
            return new ResponseEntity(
                    new NextGamezadaErrorBody("Could not edit game", HttpStatus.BAD_REQUEST.value()),
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity(row, HttpStatus.OK);
    }

    @DeleteMapping(value = "game")
    public ResponseEntity<?> deleteGame(@RequestBody List<Long> ids) {
        Long rows = gameService.deletePool(ids);
        if(Objects.isNull(rows) || rows == 0) {
            return new ResponseEntity<>(
                    new NextGamezadaErrorBody("Could not delete game(s)", HttpStatus.NOT_FOUND.value()),
                    HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

}
