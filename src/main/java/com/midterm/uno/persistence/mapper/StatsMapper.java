package com.midterm.uno.persistence.mapper;

import com.midterm.uno.persistence.model.HighScore;
import com.midterm.uno.persistence.model.PlayerWinCount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// Read-only report queries that aggregate across games. SQL in StatsMapper.xml
public interface StatsMapper {

//  Win count (and games played) per player, most wins first
    List<PlayerWinCount> winCountsByPlayer();

//  Highest single-game per-player scores, highest first
    List<HighScore> highestScores(@Param("limit") int limit);
}
