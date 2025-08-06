-- V2__initial_schema.sql
CREATE TABLE IF NOT EXISTS login_methods (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    method_name varchar(255) UNIQUE,
    PRIMARY KEY (id)
);

INSERT INTO login_methods (method_name) VALUES ('password');

CREATE TABLE IF NOT EXISTS user_logins (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    user_id BIGINT,
    method_id BIGINT,
    salt CHAR(32),
    password_hash VARCHAR(255),
    PRIMARY KEY(id),
    CONSTRAINT fk_user_id
        FOREIGN KEY(user_id)
        REFERENCES users(id),
    CONSTRAINT fk_method_id
        FOREIGN KEY(method_id)
        REFERENCES login_methods(id),
    UNIQUE (user_id, method_id)
    );

CREATE OR REPLACE FUNCTION create_user_login(p_user_id BIGINT, p_method_id BIGINT, p_salt CHAR(32), p_password_hash VARCHAR(255))
RETURNS TABLE (id BIGINT, firstname VARCHAR(255), lastname VARCHAR(255), email VARCHAR(255),
                created_at TIMESTAMP WITH TIME ZONE, updated_at TIMESTAMP WITH TIME ZONE, deleted_at TIMESTAMP WITH TIME ZONE,
                user_login_id BIGINT, method_id BIGINT, method_name VARCHAR(255), salt CHAR(32),
                password_hash VARCHAR(255))
    AS
    $$
        BEGIN
            INSERT INTO user_logins(user_id, method_id, salt, password_hash)
            VALUES(p_user_id, p_method_id, p_salt, p_password_hash);
            RETURN QUERY
            SELECT u.id, u.firstname, u.lastname, u.email, u.created_at, u.updated_at, u.deleted_at,
            ul.id, ul.method_id, lm.method_name, ul.salt, ul.password_hash
            FROM users u
            INNER JOIN user_logins ul ON ul.user_id = u.id
            INNER JOIN login_methods lm ON lm.id = ul.method_id
            WHERE u.id = p_user_id AND ul.method_id = p_method_id and u.deleted_at is null;
        END;
    $$
    LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION get_user_login(p_user_id BIGINT, p_method_id, BIGINT)
RETURNS TABLE (id BIGINT, firstname VARCHAR(255), lastname VARCHAR(255), email VARCHAR(255),
               created_at TIMESTAMP WITH TIME ZONE, updated_at TIMESTAMP WITH TIME ZONE, deleted_at TIMESTAMP WITH TIME ZONE,
               user_login_id BIGINT, method_id BIGINT, method_name VARCHAR(255), salt CHAR(32),
               password_hash VARCHAR(255))
    AS
    $$
        BEGIN
            RETURN QUERY
            SELECT u.id, u.firstname, u.lastname, u.email, u.created_at, u.updated_at, u.deleted_at,
                   ul.id, ul.method_id, lm.method_name, ul.salt, ul.password_hash
            FROM users u
            INNER JOIN user_logins ul ON ul.user_id = u.id
            INNER JOIN login_methods lm ON lm.id = ul.method_id
            WHERE ul.user_id = p_user_id AND ul.method_id = p_method_id AND u.deleted_at is null;
        END;
    $$
    LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION set_user_login(p_user_id BIGINT, p_method_id BIGINT, p_salt CHAR(32), p_password_hash VARCHAR(255))
RETURNS TABLE (id BIGINT, firstname VARCHAR(255), lastname VARCHAR(255), email VARCHAR(255),
               created_at TIMESTAMP WITH TIME ZONE, updated_at TIMESTAMP WITH TIME ZONE, deleted_at TIMESTAMP WITH TIME ZONE,
               user_login_id BIGINT, method_id BIGINT, method_name VARCHAR(255), salt CHAR(32),
               password_hash VARCHAR(255))
   AS
   $$
        BEGIN
            UPDATE user_logins (salt, password_hash) VALUES(p_salt, p_password_hash);
            RETURN QUERY
            SELECT u.id, u.firstname, u.lastname, u.email, u.created_at, u.updated_at, u.deleted_at,
                   ul.id, ul.method_id, lm.method_name, ul.salt, ul.password_hash
            FROM users u
            INNER JOIN user_logins ul ON ul.user_id = u.id
            INNER JOIN login_methods lm ON lm.id = ul.method_id
            WHERE ul.user_id = p_user_id AND ul.method_id = p_method_id AND u.deleted_at is null;
        END;
    $$
    LANGUAGE 'plpgsql';