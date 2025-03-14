CREATE TYPE role AS ENUM ('USER', 'ADMIN');

CREATE TABLE users (
    id          UUID            NOT NULL CONSTRAINT pk_users PRIMARY KEY,
    username    VARCHAR(255)    UNIQUE NOT NULL,
    email       VARCHAR(255)    NOT NULL,
    password    VARCHAR(255)    NOT NULL,
    role        role            NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
