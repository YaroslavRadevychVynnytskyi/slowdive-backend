INSERT INTO users VALUES (
    '316c4b5e-43af-4748-bd71-f03015d414b6',
    'slavko_slavik66',
    'slavik@email.com',
    '$2a$10$V6c.ONw84GGwFoy81XSfneWQgqPmCpUdeX4ZaRrAegKGDklrS5abW', --password
    'USER',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP );
INSERT INTO user_favourite_artists (user_id, artist_id)
VALUES
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM artists WHERE name = 'Led Zeppelin')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM artists WHERE name = 'Pink Floyd')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM artists WHERE name = 'Radiohead'));

INSERT INTO user_favourite_genres (user_id, genre_id)
VALUES
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM genres WHERE name = 'rock')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM genres WHERE name = 'classic-rock')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM genres WHERE name = 'alternative-rock')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM genres WHERE name = 'progressive-rock')),
    ('316c4b5e-43af-4748-bd71-f03015d414b6', (SELECT id FROM genres WHERE name = 'psychedelic-rock'));
