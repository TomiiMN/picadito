CREATE TABLE courts (
    id                     BIGINT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    club_id                BIGINT          NOT NULL,
    name                   VARCHAR(50)     NOT NULL,
    sport                  VARCHAR(20)     NOT NULL,
    surface                VARCHAR(30),
    covered                BOOLEAN         NOT NULL,
    slot_duration_minutes  SMALLINT        NOT NULL,
    base_price             NUMERIC(10, 2)  NOT NULL,
    active                 BOOLEAN         NOT NULL DEFAULT true,
    created_at             TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT fk_courts_club FOREIGN KEY (club_id) REFERENCES clubs (id),
    CONSTRAINT uq_courts_club_name UNIQUE (club_id, name),
    CONSTRAINT chk_courts_sport CHECK (sport IN ('PADEL', 'FUTBOL5', 'FUTBOL7', 'TENIS')),
    CONSTRAINT chk_courts_slot_duration CHECK (slot_duration_minutes > 0),
    CONSTRAINT chk_courts_base_price CHECK (base_price >= 0)
);
