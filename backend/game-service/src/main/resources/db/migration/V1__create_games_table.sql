CREATE TABLE games (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    match_id VARCHAR(255) NOT NULL,
    player1_id VARCHAR(255) NOT NULL,
    player2_id VARCHAR(255) NOT NULL,
    current_turn VARCHAR(255) NOT NULL,
    board VARCHAR(9) NOT NULL,
    winner_id VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_games_match_id ON games(match_id);

