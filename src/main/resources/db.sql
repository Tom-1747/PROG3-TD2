CREATE DATABASE mini_football_db;

CREATE USER mini_football_db_manager WITH PASSWORD '123456789';

GRANT CONNECT ON DATABASE mini_football_db TO mini_football_db_manager;

\c mini_football_db;

GRANT USAGE ON SCHEMA public TO mini_football_db_manager;

GRANT CREATE ON SCHEMA public TO mini_football_db_manager;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO mini_football_db_manager;

GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO mini_football_db_manager;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL ON TABLES TO mini_football_db_manager;

ALTER DEFAULT PRIVIIGES IN SCHEMA public
GRANT ALL ON SEQUENCES TO mini_football_db_manager;