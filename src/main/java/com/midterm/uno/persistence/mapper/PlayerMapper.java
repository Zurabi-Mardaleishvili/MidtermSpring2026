package com.midterm.uno.persistence.mapper;

import com.midterm.uno.persistence.model.PlayerRecord;
import org.apache.ibatis.annotations.Param;

// DAO/mapper for the players table. SQL lives in PlayerMapper.xml
public interface PlayerMapper {

// Inserts a player and populates its generated id.
    int insert(PlayerRecord player);

    PlayerRecord findById(@Param("id") long id);

    PlayerRecord findByName(@Param("name") String name);
}
