ALTER TABLE users ADD COLUMN token_version integer NOT NULL DEFAULT 0;

CREATE TABLE revoked_access_tokens (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jti        varchar(64) NOT NULL UNIQUE,
    expires_at timestamptz NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX revoked_access_tokens_expires ON revoked_access_tokens(expires_at);
