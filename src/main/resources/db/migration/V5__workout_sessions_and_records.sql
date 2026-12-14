CREATE TABLE workout_sessions (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         bigint           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    routine_id      bigint           REFERENCES routines(id) ON DELETE SET NULL,
    routine_name    varchar(100)     NOT NULL,
    status          varchar(20)      NOT NULL DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    started_at      timestamptz      NOT NULL DEFAULT now(),
    ended_at        timestamptz,
    total_volume_kg double precision NOT NULL DEFAULT 0,
    active          varchar(10)      NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at      timestamptz      NOT NULL DEFAULT now(),
    updated_at      timestamptz      NOT NULL DEFAULT now()
);
CREATE INDEX workout_sessions_user_started ON workout_sessions(user_id, started_at);

CREATE TABLE session_exercises (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_id  bigint      NOT NULL REFERENCES workout_sessions(id) ON DELETE CASCADE,
    exercise_id bigint      NOT NULL REFERENCES exercises(id) ON DELETE CASCADE,
    order_index integer     NOT NULL,
    active      varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX session_exercises_session ON session_exercises(session_id);

CREATE TABLE workout_sets (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_exercise_id bigint           NOT NULL REFERENCES session_exercises(id) ON DELETE CASCADE,
    set_order           integer          NOT NULL,
    weight_kg           double precision NOT NULL DEFAULT 0,
    reps                integer          NOT NULL DEFAULT 0,
    completed           boolean          NOT NULL DEFAULT false,
    active              varchar(10)      NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at          timestamptz      NOT NULL DEFAULT now(),
    updated_at          timestamptz      NOT NULL DEFAULT now()
);
CREATE INDEX workout_sets_session_exercise ON workout_sets(session_exercise_id);

CREATE TABLE personal_records (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     bigint           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    exercise_id bigint           NOT NULL REFERENCES exercises(id) ON DELETE CASCADE,
    weight_kg   double precision NOT NULL,
    reps        integer          NOT NULL,
    achieved_at timestamptz      NOT NULL DEFAULT now(),
    active      varchar(10)      NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at  timestamptz      NOT NULL DEFAULT now(),
    updated_at  timestamptz      NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX personal_records_user_exercise ON personal_records(user_id, exercise_id);
