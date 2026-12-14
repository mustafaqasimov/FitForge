CREATE TABLE daily_nutrition_logs (
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    bigint      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    log_date   date        NOT NULL,
    protein_g  integer     NOT NULL DEFAULT 0,
    carbs_g    integer     NOT NULL DEFAULT 0,
    fats_g     integer     NOT NULL DEFAULT 0,
    water_ml   integer     NOT NULL DEFAULT 0,
    active     varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX daily_nutrition_user_date ON daily_nutrition_logs(user_id, log_date);

CREATE TABLE body_weight_logs (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     bigint           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    weight_kg   double precision NOT NULL,
    recorded_at timestamptz      NOT NULL DEFAULT now(),
    active      varchar(10)      NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at  timestamptz      NOT NULL DEFAULT now(),
    updated_at  timestamptz      NOT NULL DEFAULT now()
);
CREATE INDEX body_weight_user_recorded ON body_weight_logs(user_id, recorded_at);
