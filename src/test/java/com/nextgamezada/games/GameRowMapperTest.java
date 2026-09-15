package com.nextgamezada.games;

import org.junit.jupiter.api.Test;

import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameRowMapperTest {

    @Test
    void mapsEveryGameField() throws Exception {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getLong("id")).thenReturn(42L);
        when(resultSet.getString("name")).thenReturn("Deep Rock Galactic");
        when(resultSet.getBoolean("is_finished")).thenReturn(true);
        when(resultSet.getBoolean("is_coop")).thenReturn(true);
        when(resultSet.getString("genre")).thenReturn("Action");
        when(resultSet.getString("price")).thenReturn("59.99");
        when(resultSet.getBoolean("on_sale")).thenReturn(false);
        when(resultSet.getInt("max_players")).thenReturn(4);

        Game game = new GameRowMapper().mapRow(resultSet, 0);

        assertEquals(42L, game.getId());
        assertEquals("Deep Rock Galactic", game.getName());
        assertTrue(game.isFinished());
        assertTrue(game.isCoop());
        assertEquals("Action", game.getGenre());
        assertEquals("59.99", game.getPrice());
        assertFalse(game.isOnSale());
        assertEquals(4, game.getMaxPlayers());
    }
}
