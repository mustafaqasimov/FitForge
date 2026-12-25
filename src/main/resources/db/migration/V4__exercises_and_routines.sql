CREATE TABLE exercises (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug         varchar(64)  NOT NULL UNIQUE,
    name         varchar(100) NOT NULL,
    muscle_group varchar(50)  NOT NULL,
    equipment    varchar(50)  NOT NULL,
    difficulty   varchar(30)  NOT NULL,
    primary_cue  varchar(500) NOT NULL,
    active       varchar(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX exercises_muscle_equipment ON exercises(muscle_group, equipment);

CREATE TABLE routines (
    id                     bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id                bigint       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                   varchar(100) NOT NULL,
    subtitle               varchar(200),
    difficulty             varchar(30)  NOT NULL DEFAULT 'Intermediate',
    estimated_duration_min integer      NOT NULL DEFAULT 45,
    focus_tags             varchar(255),
    active                 varchar(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at             timestamptz  NOT NULL DEFAULT now(),
    updated_at             timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX routines_user ON routines(user_id);

CREATE TABLE routine_exercises (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    routine_id       bigint           NOT NULL REFERENCES routines(id) ON DELETE CASCADE,
    exercise_id      bigint           NOT NULL REFERENCES exercises(id) ON DELETE CASCADE,
    order_index      integer          NOT NULL,
    target_sets      integer          NOT NULL DEFAULT 3,
    target_reps      varchar(30)      NOT NULL DEFAULT '8-12',
    target_weight_kg double precision NOT NULL DEFAULT 0,
    active           varchar(10)      NOT NULL DEFAULT 'ACTIVE' CHECK (active IN ('ACTIVE', 'INACTIVE')),
    created_at       timestamptz      NOT NULL DEFAULT now(),
    updated_at       timestamptz      NOT NULL DEFAULT now()
);
CREATE INDEX routine_exercises_routine ON routine_exercises(routine_id);

INSERT INTO exercises (slug, name, muscle_group, equipment, difficulty, primary_cue) VALUES
('ex_bench', 'Barbell Bench Press', 'Chest', 'Barbell', 'Intermediate', 'Retract scapulae, drive feet into floor, touch mid-chest.'),
('ex_incline_db', 'Incline Dumbbell Press', 'Chest', 'Dumbbell', 'Intermediate', 'Set bench to 30 degrees, control eccentric for 2 seconds.'),
('ex_cable_fly', 'Cable Chest Fly', 'Chest', 'Cable', 'Beginner', 'Keep a slight elbow bend and squeeze chest at peak contraction.'),
('ex_squat', 'Barbell Back Squat', 'Legs', 'Barbell', 'Intermediate', 'Brace core, break at hips and knees, drive through mid-foot.'),
('ex_rdl', 'Romanian Deadlift', 'Legs', 'Barbell', 'Intermediate', 'Push hips back with soft knees, keep bar close to shins.'),
('ex_leg_press', 'Leg Press', 'Legs', 'Machine', 'Beginner', 'Control depth without rounding lower back, press evenly.'),
('ex_deadlift', 'Conventional Deadlift', 'Back', 'Barbell', 'Advanced', 'Pull slack out of the bar, brace lats, drive floor away.'),
('ex_barbell_row', 'Barbell Bent-Over Row', 'Back', 'Barbell', 'Intermediate', 'Hinge at 45 degrees, pull bar to lower ribs, squeeze lats.'),
('ex_lat_pulldown', 'Lat Pulldown', 'Back', 'Cable', 'Beginner', 'Pull elbows down toward hips, avoid leaning too far back.'),
('ex_ohp', 'Overhead Barbell Press', 'Shoulders', 'Barbell', 'Intermediate', 'Squeeze glutes and core, press straight up past face.'),
('ex_lat_raise', 'Dumbbell Lateral Raise', 'Shoulders', 'Dumbbell', 'Beginner', 'Lead with elbows, raise to shoulder height with control.'),
('ex_barbell_curl', 'Barbell Bicep Curl', 'Arms', 'Barbell', 'Beginner', 'Keep elbows pinned at sides, avoid swinging torso.'),
('ex_tricep_pushdown', 'Cable Tricep Pushdown', 'Arms', 'Cable', 'Beginner', 'Lock upper arms at sides and extend fully at the bottom.');
