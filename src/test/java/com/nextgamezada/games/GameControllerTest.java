package com.nextgamezada.games;

import com.nextgamezada.exception.NextGamezadaErrorBody;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameControllerTest {

    @Test
    void deleteGameReturnsNotFoundWhenNothingWasDeleted() {
        GameService gameService = mock(GameService.class);
        GameController controller = new GameController(gameService);
        List<Long> ids = List.of(999L);
        when(gameService.deletePool(ids)).thenReturn(0L);

        ResponseEntity<?> response = controller.deleteGame(ids);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        NextGamezadaErrorBody errorBody = assertInstanceOf(NextGamezadaErrorBody.class, response.getBody());
        assertEquals("Could not delete game(s)", errorBody.getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), errorBody.getStatus());
        verify(gameService).deletePool(ids);
    }
}
