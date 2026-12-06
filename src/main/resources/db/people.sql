INSERT INTO people (id, name, birthday) VALUES
    (1, 'Ada',   946684800),
    (2, 'Bruno', 978307200),
    (3, 'Carla', 0)
ON CONFLICT(id) DO NOTHING;
