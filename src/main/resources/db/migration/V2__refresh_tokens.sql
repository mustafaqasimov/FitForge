CREATE TABLE refresh_tokens (
                                id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                user_id    bigint      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                family_id  uuid        NOT NULL,
                                token_hash varchar(64) NOT NULL UNIQUE,
                                expires_at timestamptz NOT NULL,
                                revoked_at timestamptz,
                                active     varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE','INACTIVE')),
                                created_at timestamptz NOT NULL DEFAULT now(),
                                updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX refresh_tokens_user   ON refresh_tokens(user_id);
CREATE INDEX refresh_tokens_family ON refresh_tokens(family_id);