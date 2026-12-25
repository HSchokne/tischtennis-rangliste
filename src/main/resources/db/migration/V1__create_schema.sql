CREATE TABLE
    players (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(200) COLLATE utf8mb4_uca1400_as_ci NOT NULL,
        rating INT NOT NULL DEFAULT 1000,
        created_at DATETIME (6) NOT NULL,
        CONSTRAINT uk_players_name UNIQUE (name)
    );

CREATE TABLE
    matches (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        player_a_id BIGINT NOT NULL,
        player_b_id BIGINT NOT NULL,
        played_at DATETIME (6) NOT NULL,
        winner_id BIGINT NOT NULL,
        rating_change_a INT NOT NULL,
        CONSTRAINT fk_matches_player_a FOREIGN KEY (player_a_id) REFERENCES players (id),
        CONSTRAINT fk_matches_player_b FOREIGN KEY (player_b_id) REFERENCES players (id),
        CONSTRAINT fk_matches_winner FOREIGN KEY (winner_id) REFERENCES players (id),
        CONSTRAINT ck_matches_different_players CHECK (player_a_id <> player_b_id),
        CONSTRAINT ck_matches_winner_played CHECK (winner_id IN (player_a_id, player_b_id)),
        INDEX ix_matches_played_at (played_at, id)
    );

CREATE TABLE
    match_sets (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        match_id BIGINT NOT NULL,
        set_number INT NOT NULL,
        points_a INT NOT NUll,
        points_b INT NOT NUll,
        CONSTRAINT fk_match_sets_match FOREIGN KEY (match_id) REFERENCES matches (id),
        CONSTRAINT uk_match_sets_number UNIQUE (match_id, set_number)
    );