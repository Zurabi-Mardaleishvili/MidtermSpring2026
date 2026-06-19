package com.midterm.uno.persistence.mapper;

import com.midterm.uno.persistence.model.RoundRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// DAO/mapper for the {@code rounds} table. SQL lives in RoundMapper.xml
public interface RoundMapper {

    int insert(RoundRecord round);

    List<RoundRecord> findByGameId(@Param("gameId") long gameId);
}
