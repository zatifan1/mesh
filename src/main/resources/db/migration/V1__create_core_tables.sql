CREATE SCHEMA IF NOT EXISTS testapp_mesh;

CREATE TABLE IF NOT EXISTS testapp_mesh."user"
(
    id            BIGINT PRIMARY KEY,
    name          VARCHAR(500) NOT NULL,
    date_of_birth DATE         NOT NULL,
    password      VARCHAR(500) NOT NULL,
    CONSTRAINT ck_user_password_length CHECK (char_length(password) BETWEEN 8 AND 500)
);

CREATE TABLE IF NOT EXISTS testapp_mesh.account
(
    id              BIGINT PRIMARY KEY,
    user_id         BIGINT         NOT NULL UNIQUE,
    balance         NUMERIC(19, 2) NOT NULL,
    initial_balance NUMERIC(19, 2) NOT NULL,
    CONSTRAINT fk_account_user FOREIGN KEY (user_id) REFERENCES testapp_mesh."user" (id),
    CONSTRAINT ck_account_balance_non_negative CHECK (balance >= 0),
    CONSTRAINT ck_account_initial_balance_non_negative CHECK (initial_balance >= 0)
);

CREATE TABLE IF NOT EXISTS testapp_mesh.email_data
(
    id      BIGINT PRIMARY KEY,
    user_id BIGINT       NOT NULL,
    email   VARCHAR(200) NOT NULL UNIQUE,
    CONSTRAINT fk_email_data_user FOREIGN KEY (user_id) REFERENCES testapp_mesh."user" (id)
);

CREATE TABLE IF NOT EXISTS testapp_mesh.phone_data
(
    id      BIGINT PRIMARY KEY,
    user_id BIGINT      NOT NULL,
    phone   VARCHAR(13) NOT NULL UNIQUE,
    CONSTRAINT fk_phone_data_user FOREIGN KEY (user_id) REFERENCES testapp_mesh."user" (id)
);

CREATE INDEX IF NOT EXISTS idx_user_date_of_birth ON testapp_mesh."user" (date_of_birth);
CREATE INDEX IF NOT EXISTS idx_user_name ON testapp_mesh."user" (name);
CREATE INDEX IF NOT EXISTS idx_email_data_user_id ON testapp_mesh.email_data (user_id);
CREATE INDEX IF NOT EXISTS idx_phone_data_user_id ON testapp_mesh.phone_data (user_id);
