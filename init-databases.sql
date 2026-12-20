-- Service 1 : technician-service
CREATE USER technician_db_user WITH PASSWORD 'tech_secret_pwd';
CREATE DATABASE technician_db OWNER technician_db_user;

\connect technician_db
GRANT ALL ON SCHEMA public TO technician_db_user;

-- Service 2 : request-service
CREATE USER request_db_user WITH PASSWORD 'request_secret_pwd';
CREATE DATABASE request_db OWNER request_db_user;

\connect request_db
GRANT ALL ON SCHEMA public TO request_db_user;
