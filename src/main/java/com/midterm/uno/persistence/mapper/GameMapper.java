package com.midterm.uno.persistence.mapper;

import com.midterm.uno.persistence.model.GameRecord;
import com.midterm.uno.persistence.model.GameSummary;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// DAO/mapper for the games table. SQL lives in GameMapper.xml
public interface GameMapper {

// Inserts a game and populates its generated id
    int insert(GameRecord game);

    GameRecord findById(@Param("id") long id);

// Most recently finished games first (report: recent games)
    List<GameSummary> findRecentGames(@Param("limit") int limit);
}
