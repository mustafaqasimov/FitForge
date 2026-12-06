CREATE TABLE users (
                       id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       user_name  varchar(50)  NOT NULL,
                       email      varchar(255) NOT NULL,
                       password   varchar(100) NOT NULL,
                       role       varchar(10)  NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN')),
                       active     varchar(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE','INACTIVE')),
                       created_at timestamptz  NOT NULL DEFAULT now(),
                       updated_at timestamptz  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX users_email_active ON users(email) WHERE active = 'ACTIVE';