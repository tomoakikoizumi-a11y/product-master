-- Create the application user and database in PostgreSQL.
-- Usage: psql -U postgres -f setup/create_database.sql
CREATE USER master_app WITH PASSWORD 'master_app';
CREATE DATABASE master_db OWNER master_app ENCODING 'UTF8' TEMPLATE template0;
