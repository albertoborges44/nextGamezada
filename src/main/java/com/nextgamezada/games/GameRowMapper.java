package com.nextgamezada.games;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class GameRowMapper implements RowMapper<Game> {

    @Override
    public Game mapRow(ResultSet resultSet, int rowNumber) throws SQLException {
        Game game = new Game();
        game.setId(resultSet.getLong("id"));
        game.setName(resultSet.getString("name"));
        game.setFinished(resultSet.getBoolean("is_finished"));
        game.setCoop(resultSet.getBoolean("is_coop"));
        game.setGenre(resultSet.getString("genre"));
        game.setPrice(resultSet.getString("price"));
        game.setOnSale(resultSet.getBoolean("on_sale"));
        game.setMaxPlayers(resultSet.getInt("max_players"));
        return game;
    }
}
