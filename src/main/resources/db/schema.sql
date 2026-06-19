-- UNO game-history schema
-- Targets H2, but uses only portable SQL so it also runs on SQLite/PostgreSQL/MySQL.
-- The script is idempotent (IF NOT EXISTS) so it can run safely on every startup.

-- A unique player, identified by display name. The same "Bot1" or "You" across
-- many games maps to a single row so statistics aggregate over time.
CREATE TABLE IF NOT EXISTS players (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- One completed game (a CLI session that played one or more rounds).
-- Stores start/end timestamps, how many rounds were played, the RNG seed,
-- and the overall winner (the player with the highest accumulated score).
CREATE TABLE IF NOT EXISTS games (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    started_at       TIMESTAMP NOT NULL,
    ended_at         TIMESTAMP NOT NULL,
    total_rounds     INT       NOT NULL,
    seed             BIGINT,
    winner_player_id BIGINT,
    CONSTRAINT fk_games_winner FOREIGN KEY (winner_player_id) REFERENCES players (id)
);

-- One round within a game: the player who emptied their hand and the points
-- they scored from the opponents' remaining cards.
CREATE TABLE IF NOT EXISTS rounds (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id          BIGINT NOT NULL,
    round_number     INT    NOT NULL,
    winner_player_id BIGINT NOT NULL,
    points           INT    NOT NULL,
    CONSTRAINT fk_rounds_game   FOREIGN KEY (game_id)          REFERENCES games (id)   ON DELETE CASCADE,
    CONSTRAINT fk_rounds_winner FOREIGN KEY (winner_player_id) REFERENCES players (id),
    CONSTRAINT uq_rounds_game_number UNIQUE (game_id, round_number)
);

-- Final per-player score for a game (sum of that player's round points),
-- plus a flag marking the game's overall winner.
CREATE TABLE IF NOT EXISTS scores (
    id          BIGINT  AUTO_INCREMENT PRIMARY KEY,
    game_id     BIGINT  NOT NULL,
    player_id   BIGINT  NOT NULL,
    total_score INT     NOT NULL,
    is_winner   BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_scores_game   FOREIGN KEY (game_id)   REFERENCES games (id)   ON DELETE CASCADE,
    CONSTRAINT fk_scores_player FOREIGN KEY (player_id) REFERENCES players (id),
    CONSTRAINT uq_scores_game_player UNIQUE (game_id, player_id)
);

CREATE INDEX IF NOT EXISTS idx_scores_player ON scores (player_id);
CREATE INDEX IF NOT EXISTS idx_rounds_game   ON rounds (game_id);
