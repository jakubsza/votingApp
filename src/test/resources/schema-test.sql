CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    is_blocked BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS elections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    min_choices INT NOT NULL,
    max_choices INT NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS voting_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    option_label VARCHAR(255) NOT NULL,
    election_id BIGINT NOT NULL,
    CONSTRAINT fk_voting_option_election FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    election_id BIGINT NOT NULL,
    CONSTRAINT uq_vote UNIQUE (user_id, election_id),
    CONSTRAINT fk_vote_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_vote_election FOREIGN KEY (election_id) REFERENCES elections(id)
);

CREATE TABLE IF NOT EXISTS vote_options (
    vote_id BIGINT NOT NULL,
    voting_option_id BIGINT NOT NULL,
    PRIMARY KEY (vote_id, voting_option_id),
    CONSTRAINT fk_vote_option_vote FOREIGN KEY (vote_id) REFERENCES votes(id) ON DELETE CASCADE,
    CONSTRAINT fk_vote_option_voting_option FOREIGN KEY (voting_option_id) REFERENCES voting_options(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    roles VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, roles),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

