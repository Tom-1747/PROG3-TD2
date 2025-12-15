CREATE TYPE player_role AS ENUM ('GK', 'DEF', 'MIDF', 'STR');
CREATE TYPE team_continent AS ENUM ('AFRICA', 'EUROPA', 'ASIA', 'AMERICA');

CREATE TABLE IF NOT EXISTS team (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    continent team_continent NOT NULL;
);

CREATE TABLE IF NOT EXISTS player (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    age INT CHECK (age >= 0 AND age <= 70),
    position player_role NOT NULL,
    id_team INT REFERENCES team(id) ON DELETE SET NULL;
);

