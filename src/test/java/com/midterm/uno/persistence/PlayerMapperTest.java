package com.midterm.uno.persistence;

import com.midterm.uno.persistence.mapper.PlayerMapper;
import com.midterm.uno.persistence.model.PlayerRecord;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Mapper/DAO-level tests for {@link PlayerMapper} against an isolated in-memory
 * H2 database, verifying insert, lookup, generated keys, and the unique-name
 * constraint that backs the "find or create" behavior.
 */
class PlayerMapperTest {

    private SqlSessionFactory factory;

    @BeforeEach
    void setUp() {
        factory = PersistenceTestSupport.inMemoryFactory();
    }

    @Test
    void insertPopulatesGeneratedKeyAndIsRetrievable() {
        try (SqlSession session = factory.openSession()) {
            PlayerMapper players = session.getMapper(PlayerMapper.class);

            assertNull(players.findByName("Zoe"), "player should not exist yet");

            PlayerRecord zoe = new PlayerRecord("Zoe");
            players.insert(zoe);
            session.commit();

            assertNotNull(zoe.getId(), "insert populates the generated id");

            PlayerRecord byName = players.findByName("Zoe");
            assertNotNull(byName, "player is found by name");
            assertEquals(zoe.getId(), byName.getId());

            PlayerRecord byId = players.findById(zoe.getId());
            assertEquals("Zoe", byId.getName());
            assertNotNull(byId.getCreatedAt(), "created_at default is populated");
        }
    }

    @Test
    void duplicateNameViolatesUniqueConstraint() {
        try (SqlSession session = factory.openSession()) {
            PlayerMapper players = session.getMapper(PlayerMapper.class);
            players.insert(new PlayerRecord("Dup"));
            session.commit();

            assertThrows(RuntimeException.class, () -> {
                players.insert(new PlayerRecord("Dup"));
                session.commit();
            }, "the players.name unique constraint must reject duplicates");
        }
    }
}
