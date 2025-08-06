-- V1__initial_schema.sql
CREATE TABLE IF NOT EXISTS users (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    firstname VARCHAR(255),
    lastname VARCHAR(255),
    email varchar(255) UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, -- Valfritt men bra att ha
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, -- Valfritt men bra att ha
    deleted_at TIMESTAMP WITH TIME ZONE, -- Kolumn för soft delete
    PRIMARY KEY(id)
);

INSERT INTO USERS (firstname, lastname, email)
VALUES('Ludde', 'Sanslös', 'ludde@hittepa.se') ON CONFLICT (email) DO NOTHING;
INSERT INTO USERS (firstname, lastname, email)
VALUES('Marcel', 'Proust', 'marcel.proust@authors.com') ON CONFLICT (email) DO NOTHING;

CREATE OR REPLACE FUNCTION get_users()
   RETURNS TABLE(id bigint, email VARCHAR(255), firstname VARCHAR(255), lastname VARCHAR(255),
                created_at TIMESTAMP WITH TIME ZONE, updated_at TIMESTAMP WITH TIME ZONE, deleted_at TIMESTAMP WITH TIME ZONE)
   AS
   $$
        BEGIN
            RETURN QUERY
            SELECT u.id, u.email, u.firstname, u.lastname, u.created_at, u.updated_at, u.deleted_at
            FROM users u WHERE u.deleted_at is null;
        END;
   $$
   LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION get_user(p_id BIGINT)
RETURNS SETOF users
    AS
    $$
        BEGIN
            RETURN QUERY SELECT u.* FROM users u WHERE u.id = p_id AND u.deleted_at is null;
        END;
    $$
    LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION create_user (p_firstname VARCHAR(255), p_lastname VARCHAR(255), p_email VARCHAR(255))
    RETURNS SETOF users
    AS
    $$
        DECLARE v_id BIGINT;
        BEGIN
            INSERT INTO users (firstname, lastname, email) VALUES (p_firstname, p_lastname, p_email)
            RETURNING id INTO v_id;
            RETURN QUERY SELECT u.* FROM users u WHERE u.id = v_id;
        END;
    $$
    LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION remove_user (p_id BIGINT)
    RETURNS int
    AS
    $$
        DECLARE
            rows_affected int;
        BEGIN
            UPDATE users SET deleted_at = CURRENT_TIMESTAMP WHERE id = p_id;
            GET DIAGNOSTICS rows_affected = ROW_COUNT;
            RETURN rows_affected;
        END;
    $$
    LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION set_user (p_id BIGINT, p_firstname VARCHAR(255), p_lastname VARCHAR(255), p_email VARCHAR(255))
    RETURNS SETOF users
    AS
    $$
        BEGIN
            UPDATE users u SET
                firstname = p_firstname,
                lastname = p_lastname,
                email = p_email,
                updated_at = CURRENT_TIMESTAMP
            WHERE u.id = p_id;
            RETURN QUERY SELECT u.* FROM users u WHERE u.id = p_id;
        END;
    $$
    LANGUAGE 'plpgsql';