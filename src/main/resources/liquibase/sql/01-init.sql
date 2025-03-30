CREATE EXTENSION IF NOT EXISTS "uuid-ossp" WITH SCHEMA public;

COMMENT ON EXTENSION "uuid-ossp" IS 'generate universally unique identifiers (UUIDs)';

CREATE TYPE role AS ENUM ('USER', 'ADMIN');

CREATE TABLE artists (
    id          uuid default uuid_generate_v4()        NOT NULL CONSTRAINT pk_artists PRIMARY KEY,
    name        VARCHAR(255)    NOT NULL,
    spotify_id  VARCHAR(255),
    deezer_id   VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE genres (
    id          uuid default uuid_generate_v4()        NOT NULL CONSTRAINT pk_genres PRIMARY KEY,
    name        VARCHAR(255)    NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE artist_genres (
    artist_id UUID NOT NULL,
    genre_id UUID NOT NULL,
    CONSTRAINT pk_artist_genres PRIMARY KEY (artist_id, genre_id),
    CONSTRAINT fk_artist_genres_artist_id FOREIGN KEY (artist_id) REFERENCES artists(id) ON DELETE CASCADE,
    CONSTRAINT fk_artist_genres_genre_id FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
);

CREATE TABLE users (
    id               uuid default uuid_generate_v4()    NOT NULL CONSTRAINT pk_users PRIMARY KEY,
    username         VARCHAR(255)    UNIQUE NOT NULL,
    email            VARCHAR(255)    NOT NULL,
    password         VARCHAR(255)    NOT NULL,
    role             role            NOT NULL,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE images(
                       id          uuid default uuid_generate_v4()        NOT NULL CONSTRAINT pk_images PRIMARY KEY,
                       user_id     UUID            NOT NULL,
                       content     BYTEA           NOT NULL,
                       mime_type   VARCHAR(255)    NOT NULL,
                       file_name   VARCHAR(255)    NOT NULL,
                       file_size   BIGINT          NOT NULL,
                       created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_images_user_id FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE user_favourite_artists (
    user_id     UUID            NOT NULL,
    artist_id   UUID            NOT NULL,
    PRIMARY KEY (user_id, artist_id),
    CONSTRAINT fk_user_favourite_artists_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_favourite_artists_artist_id FOREIGN KEY (artist_id) REFERENCES artists(id) ON DELETE CASCADE
);

CREATE TABLE user_favourite_genres (
    user_id     UUID            NOT NULL,
    genre_id    UUID            NOT NULL,
    PRIMARY KEY (user_id, genre_id),
    CONSTRAINT fk_user_favourite_genres_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_favourite_genres_artist_id FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
);
