package com.midterm.uno.persistence.mapper;

import com.midterm.uno.persistence.model.ScoreRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// DAO/mapper for the {@code scores} table. SQL lives in ScoreMapper.xml
public interface ScoreMapper {

    int insert(ScoreRecord score);

// Final scores for one game, joined with player names, highest first
    List<ScoreRecord> findByGameId(@Param("gameId") long gameId);
}
