ALTER TABLE users
    ADD COLUMN owner_status VARCHAR(20)
        CHECK (owner_status IN ('PENDING', 'APPROVED', 'REJECTED'));

ALTER TABLE users
    ADD CONSTRAINT chk_users_owner_status CHECK (
        (role = 'OWNER'  AND owner_status IS NOT NULL) OR
        (role <> 'OWNER' AND owner_status IS NULL)
    );
