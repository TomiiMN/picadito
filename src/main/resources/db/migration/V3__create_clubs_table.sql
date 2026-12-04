CREATE TABLE clubs (
    id          BIGINT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id    BIGINT          NOT NULL,
    name        VARCHAR(100)    NOT NULL,
    address     VARCHAR(200)    NOT NULL,
    city        VARCHAR(100)    NOT NULL,
    phone       VARCHAR(30)     NOT NULL,
    active      BOOLEAN         NOT NULL DEFAULT true,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT fk_clubs_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE INDEX idx_clubs_owner_id ON clubs (owner_id);
