-- Bulk insert for artists
INSERT INTO artists (name, spotify_id, deezer_id)
VALUES
-- Rock artists
('Led Zeppelin', '36QJpDe2go2KgaRleHCDTp', '342002'),
('Pink Floyd', '0k17h0D3J5VfsdmQ1iZtE9', '246791'),
('Radiohead', '4Z8W4fKeB5YxbusRsdQVPb', '399'),
('The Beatles', '3WrFJ7ztbogyGnTHbHJFl2', '1'),
('Queen', '1dfeR4HaWDbWqFHLkxsg1d', '412'),
('The Rolling Stones', '22bE4uQ6baNwSHPVcDxLCe', '1445'),
('Nirvana', '6olE6TJLqED3rqDCT0FyPh', '892'),
('Arctic Monkeys', '7Ln80lUS6He07XvHI8qqHH', '4910'),
('The Strokes', '0epOFNiUfyON9EYx7Tpr6V', '657'),
('Tame Impala', '5INjqkS1o8h1imAzPqGZBb', '527181'),

-- Hip-hop artists
('Kendrick Lamar', '2YZyLoL8N0Wb9xBt1NhZWg', '525046'),
('Tyler, The Creator', '4V8LLVI7PbaPR0K2TGSxFF', '167632'),
('Run The Jewels', '4RnBFZRiMLRyZy0AzzTg2C', '7333559'),
('Kanye West', '5K4W6rqBFWDnAN6FQUkS6x', '230'),
('MF DOOM', '2pAWfrd7WFF3XhVt9GooDL', '59825'),
('A Tribe Called Quest', '0hJdGOXFz3xP9LI5YAKb1F', '1109'),
('J. Cole', '6l3HvQ5sa6mXTsMTB19rO5', '325648'),
('Joey Bada$$', '2P5sC9cVZDToPxyomzF1UH', '5191524'),
('Denzel Curry', '6fxyWGO0qB6y3LKvelLEiJ', '4495976'),
('BROCKHAMPTON', '1Bl6wpkWCQ4KVgnASpvzzA', '11242554'),

-- Electronic artists
('Aphex Twin', '6kBDZFXuLrZgHnvmPu4gMw', '898'),
('Boards of Canada', '2VAvhf61GgLYmJBtqtQsx4', '600'),
('Four Tet', '7Eu1txygG6nJttLHbZdQOh', '13530'),
('Burial', '0uCCBpmg6MrPb1KY2msceF', '8351'),
('Jon Hopkins', '7yxi31szvlbwvKq9dYOmFI', '343243'),
('Flying Lotus', '29XOeO6KIWxGthejQqn793', '312670'),
('Jamie xx', '7A0awCXkE1FtSU8B0qwOJQ', '2670442'),
('Bonobo', '0cmWgDlu9CwTgxPhf403hb', '339905'),
('Autechre', '6DxIEKq8qmR0Iy9lMCfjGH', '3254'),
('Massive Attack', '6FXMGgJwohJLUSr5nVlf9X', '8233'),

-- Jazz artists
('Miles Davis', '0kbYTNQb4Pb1rPbbaF0pT4', '492'),
('John Coltrane', '2hGh5VOeeqimQFxqXvfCUf', '887'),
('Kamasi Washington', '6HQYnRM4OzToCYPpVBInuU', '8358850'),
('Charles Mingus', '1W8TbFzNS15VwsempfY12H', '5550'),
('Herbie Hancock', '2ZvrvbQNrHKwjT7qfGFFUW', '1181'),
('Thelonious Monk', '4PDpGtF16XpqvXxsrFwTgz', '6114'),
('Art Blakey', '5ZCQ4TCJlpuGQZcCmSCPxp', '4920'),
('Sonny Rollins', '3CquYbVG2hRO3wZ8WXNl3i', '16911'),
('Bill Evans', '4jXfFzeP66Zy67HM2mvIIF', '5235'),
('Sun Ra', '0tIODqE5B01Bpx7RVhTXob', '13539'),

-- Pop artists
('Dua Lipa', '6M2wZ9GZgrQXHCFfjv46we', '10172178'),
('Billie Eilish', '6qqNVTkY8uBg9cP3Jd7DAH', '9635624'),
('Charli XCX', '25uiPmTg16RbhZWAqwLBy5', '3977201'),
('Frank Ocean', '2h93pZq0e7k5yf4dywlkpM', '1319744'),
('Lorde', '163tK9Wjr9P9DmM0AVK7lm', '4776100'),
('FKA twigs', '6nB0iY1cjSY1KyhYyuIIKH', '5453025'),
('The Weeknd', '1Xyo4u8uXC1ZmMpatF05PJ', '4050205'),
('SZA', '7tYKF4w9nC0nq9CsPZTHyP', '9733249'),
('Janelle Monáe', '6ueGR6SWhUJfvEhqkvMsVs', '3692601'),
('Rosalía', '7ltDVBr6mKbRvohxheJ9h1', '9621020');

DO $$
DECLARE
    -- Artist IDs
led_zeppelin_id UUID;
    pink_floyd_id UUID;
    radiohead_id UUID;
    beatles_id UUID;
    queen_id UUID;
    rolling_stones_id UUID;
    nirvana_id UUID;
    arctic_monkeys_id UUID;
    strokes_id UUID;
    tame_impala_id UUID;

    kendrick_lamar_id UUID;
    tyler_creator_id UUID;
    run_jewels_id UUID;
    kanye_west_id UUID;
    mf_doom_id UUID;

    aphex_twin_id UUID;
    boards_canada_id UUID;
    four_tet_id UUID;
    burial_id UUID;
    jon_hopkins_id UUID;

    miles_davis_id UUID;
    john_coltrane_id UUID;
    kamasi_washington_id UUID;

    dua_lipa_id UUID;
    billie_eilish_id UUID;
    charli_xcx_id UUID;

    -- Genre IDs
    rock_id UUID;
    classic_rock_id UUID;
    hard_rock_id UUID;
    prog_rock_id UUID;
    psychedelic_rock_id UUID;
    alternative_rock_id UUID;
    experimental_id UUID;
    indie_rock_id UUID;
    grunge_id UUID;

    hip_hop_id UUID;
    conscious_hip_hop_id UUID;
    alternative_hip_hop_id UUID;

    electronic_id UUID;
    idm_id UUID;
    ambient_id UUID;
    techno_id UUID;

    jazz_id UUID;
    modal_jazz_id UUID;
    free_jazz_id UUID;

    pop_id UUID;
    dance_pop_id UUID;
    electropop_id UUID;
    hyperpop_id UUID;
BEGIN
    -- Get artist IDs
SELECT id INTO led_zeppelin_id FROM artists WHERE name = 'Led Zeppelin';
SELECT id INTO pink_floyd_id FROM artists WHERE name = 'Pink Floyd';
SELECT id INTO radiohead_id FROM artists WHERE name = 'Radiohead';
SELECT id INTO beatles_id FROM artists WHERE name = 'The Beatles';
SELECT id INTO queen_id FROM artists WHERE name = 'Queen';
SELECT id INTO rolling_stones_id FROM artists WHERE name = 'The Rolling Stones';
SELECT id INTO nirvana_id FROM artists WHERE name = 'Nirvana';
SELECT id INTO arctic_monkeys_id FROM artists WHERE name = 'Arctic Monkeys';
SELECT id INTO strokes_id FROM artists WHERE name = 'The Strokes';
SELECT id INTO tame_impala_id FROM artists WHERE name = 'Tame Impala';

SELECT id INTO kendrick_lamar_id FROM artists WHERE name = 'Kendrick Lamar';
SELECT id INTO tyler_creator_id FROM artists WHERE name = 'Tyler, The Creator';
SELECT id INTO run_jewels_id FROM artists WHERE name = 'Run The Jewels';
SELECT id INTO kanye_west_id FROM artists WHERE name = 'Kanye West';
SELECT id INTO mf_doom_id FROM artists WHERE name = 'MF DOOM';

SELECT id INTO aphex_twin_id FROM artists WHERE name = 'Aphex Twin';
SELECT id INTO boards_canada_id FROM artists WHERE name = 'Boards of Canada';
SELECT id INTO four_tet_id FROM artists WHERE name = 'Four Tet';
SELECT id INTO burial_id FROM artists WHERE name = 'Burial';
SELECT id INTO jon_hopkins_id FROM artists WHERE name = 'Jon Hopkins';

SELECT id INTO miles_davis_id FROM artists WHERE name = 'Miles Davis';
SELECT id INTO john_coltrane_id FROM artists WHERE name = 'John Coltrane';
SELECT id INTO kamasi_washington_id FROM artists WHERE name = 'Kamasi Washington';

SELECT id INTO dua_lipa_id FROM artists WHERE name = 'Dua Lipa';
SELECT id INTO billie_eilish_id FROM artists WHERE name = 'Billie Eilish';
SELECT id INTO charli_xcx_id FROM artists WHERE name = 'Charli XCX';

-- Get genre IDs
SELECT id INTO rock_id FROM genres WHERE name = 'rock';
SELECT id INTO classic_rock_id FROM genres WHERE name = 'classic-rock';
SELECT id INTO hard_rock_id FROM genres WHERE name = 'hard-rock';
SELECT id INTO prog_rock_id FROM genres WHERE name = 'progressive-rock';
SELECT id INTO psychedelic_rock_id FROM genres WHERE name = 'psychedelic-rock';
SELECT id INTO alternative_rock_id FROM genres WHERE name = 'alternative-rock';
SELECT id INTO experimental_id FROM genres WHERE name = 'experimental';
SELECT id INTO indie_rock_id FROM genres WHERE name = 'indie-rock';
SELECT id INTO grunge_id FROM genres WHERE name = 'grunge';

SELECT id INTO hip_hop_id FROM genres WHERE name = 'hip-hop';
SELECT id INTO conscious_hip_hop_id FROM genres WHERE name = 'conscious-hip-hop';
SELECT id INTO alternative_hip_hop_id FROM genres WHERE name = 'alternative-hip-hop';

SELECT id INTO electronic_id FROM genres WHERE name = 'electronic';
SELECT id INTO idm_id FROM genres WHERE name = 'idm';
SELECT id INTO ambient_id FROM genres WHERE name = 'ambient';
SELECT id INTO techno_id FROM genres WHERE name = 'techno';

SELECT id INTO jazz_id FROM genres WHERE name = 'jazz';
SELECT id INTO modal_jazz_id FROM genres WHERE name = 'modal-jazz';
SELECT id INTO free_jazz_id FROM genres WHERE name = 'free-jazz';

SELECT id INTO pop_id FROM genres WHERE name = 'pop';
SELECT id INTO dance_pop_id FROM genres WHERE name = 'dance-pop';
SELECT id INTO electropop_id FROM genres WHERE name = 'electropop';
SELECT id INTO hyperpop_id FROM genres WHERE name = 'hyperpop';

-- Insert artist-genre associations
-- Led Zeppelin
INSERT INTO artist_genres (artist_id, genre_id) VALUES (led_zeppelin_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (led_zeppelin_id, classic_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (led_zeppelin_id, hard_rock_id);

-- Pink Floyd
INSERT INTO artist_genres (artist_id, genre_id) VALUES (pink_floyd_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (pink_floyd_id, prog_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (pink_floyd_id, psychedelic_rock_id);

-- Radiohead
INSERT INTO artist_genres (artist_id, genre_id) VALUES (radiohead_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (radiohead_id, alternative_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (radiohead_id, experimental_id);

-- The Beatles
INSERT INTO artist_genres (artist_id, genre_id) VALUES (beatles_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (beatles_id, classic_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (beatles_id, pop_id);

-- Queen
INSERT INTO artist_genres (artist_id, genre_id) VALUES (queen_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (queen_id, classic_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (queen_id, hard_rock_id);

-- The Rolling Stones
INSERT INTO artist_genres (artist_id, genre_id) VALUES (rolling_stones_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (rolling_stones_id, classic_rock_id);

-- Nirvana
INSERT INTO artist_genres (artist_id, genre_id) VALUES (nirvana_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (nirvana_id, alternative_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (nirvana_id, grunge_id);

-- Arctic Monkeys
INSERT INTO artist_genres (artist_id, genre_id) VALUES (arctic_monkeys_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (arctic_monkeys_id, indie_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (arctic_monkeys_id, alternative_rock_id);

-- The Strokes
INSERT INTO artist_genres (artist_id, genre_id) VALUES (strokes_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (strokes_id, indie_rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (strokes_id, alternative_rock_id);

-- Tame Impala
INSERT INTO artist_genres (artist_id, genre_id) VALUES (tame_impala_id, rock_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (tame_impala_id, psychedelic_rock_id);

-- Kendrick Lamar
INSERT INTO artist_genres (artist_id, genre_id) VALUES (kendrick_lamar_id, hip_hop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (kendrick_lamar_id, conscious_hip_hop_id);

-- Tyler, The Creator
INSERT INTO artist_genres (artist_id, genre_id) VALUES (tyler_creator_id, hip_hop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (tyler_creator_id, alternative_hip_hop_id);

-- Run The Jewels
INSERT INTO artist_genres (artist_id, genre_id) VALUES (run_jewels_id, hip_hop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (run_jewels_id, alternative_hip_hop_id);

-- Kanye West
INSERT INTO artist_genres (artist_id, genre_id) VALUES (kanye_west_id, hip_hop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (kanye_west_id, pop_id);

-- MF DOOM
INSERT INTO artist_genres (artist_id, genre_id) VALUES (mf_doom_id, hip_hop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (mf_doom_id, alternative_hip_hop_id);

-- Aphex Twin
INSERT INTO artist_genres (artist_id, genre_id) VALUES (aphex_twin_id, electronic_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (aphex_twin_id, idm_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (aphex_twin_id, ambient_id);

-- Boards of Canada
INSERT INTO artist_genres (artist_id, genre_id) VALUES (boards_canada_id, electronic_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (boards_canada_id, idm_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (boards_canada_id, ambient_id);

-- Four Tet
INSERT INTO artist_genres (artist_id, genre_id) VALUES (four_tet_id, electronic_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (four_tet_id, idm_id);

-- Burial
INSERT INTO artist_genres (artist_id, genre_id) VALUES (burial_id, electronic_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (burial_id, ambient_id);

-- Jon Hopkins
INSERT INTO artist_genres (artist_id, genre_id) VALUES (jon_hopkins_id, electronic_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (jon_hopkins_id, techno_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (jon_hopkins_id, ambient_id);

-- Miles Davis
INSERT INTO artist_genres (artist_id, genre_id) VALUES (miles_davis_id, jazz_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (miles_davis_id, modal_jazz_id);

-- John Coltrane
INSERT INTO artist_genres (artist_id, genre_id) VALUES (john_coltrane_id, jazz_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (john_coltrane_id, free_jazz_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (john_coltrane_id, modal_jazz_id);

-- Kamasi Washington
INSERT INTO artist_genres (artist_id, genre_id) VALUES (kamasi_washington_id, jazz_id);

-- Dua Lipa
INSERT INTO artist_genres (artist_id, genre_id) VALUES (dua_lipa_id, pop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (dua_lipa_id, dance_pop_id);

-- Billie Eilish
INSERT INTO artist_genres (artist_id, genre_id) VALUES (billie_eilish_id, pop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (billie_eilish_id, electropop_id);

-- Charli XCX
INSERT INTO artist_genres (artist_id, genre_id) VALUES (charli_xcx_id, pop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (charli_xcx_id, electropop_id);
INSERT INTO artist_genres (artist_id, genre_id) VALUES (charli_xcx_id, hyperpop_id);
END $$;
