CREATE TABLE opening_hours (
    id           BIGINT    GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    club_id      BIGINT    NOT NULL,
    day_of_week  SMALLINT  NOT NULL,
    closed       BOOLEAN   NOT NULL DEFAULT false,
    open_time    TIME,
    close_time   TIME,
    CONSTRAINT fk_opening_hours_club FOREIGN KEY (club_id) REFERENCES clubs (id),
    CONSTRAINT uq_opening_hours_club_day UNIQUE (club_id, day_of_week),
    CONSTRAINT chk_opening_hours_day_of_week CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT chk_opening_hours_times CHECK (
        (closed AND open_time IS NULL AND close_time IS NULL)
        OR (NOT closed AND open_time IS NOT NULL AND close_time IS NOT NULL
            AND open_time < close_time)
    )
);
