package com.nextgamezada.gamesInPool;

import com.nextgamezada.games.Game;
import com.nextgamezada.games.GameRowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class GamesInPoolDaoImpl implements GamesInPoolDAO {

    NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private static final String ID = "id";

    private static final String GAME_ID = "gameId";

    private static final String POOL_ID = "poolId";

    @Autowired
    public void setNamedParameterJdbcTemplate(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public List<Game> findByPoolId(long poolId) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put(ID, poolId);

        String sql = """
                SELECT g.id,
                       g.name,
                       g."isFinished" AS is_finished,
                       g."isCoop" AS is_coop,
                       g.genre,
                       g.price,
                       g."onSale" AS on_sale,
                       g."maxPlayers" AS max_players
                from "gamesInPool" gip
                join games g on gip."gameID" = g.id 
                join pools p on gip."poolID" = p.id 
                where gip."poolID" = :id 
                """;

        return namedParameterJdbcTemplate.query(sql, parametros, new GameRowMapper());
    }

    @Override
    public void addGameToPool(long poolId, long gameId) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put(GAME_ID, gameId);
        parametros.put(POOL_ID, poolId);

        String sql = """
                INSERT INTO "gamesInPool"("gameID", "poolID") 
                VALUES(:gameId, :poolId)
                """;

        namedParameterJdbcTemplate.update(sql, parametros);
    }

}
