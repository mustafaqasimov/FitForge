ALTER TABLE users ADD COLUMN streak_days integer NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN level varchar(50) NOT NULL DEFAULT 'Beginner';
ALTER TABLE users ADD COLUMN active_plan varchar(100) NOT NULL DEFAULT 'Hypertrophy Block • Week 1';
ALTER TABLE users ADD COLUMN workouts_target integer NOT NULL DEFAULT 5;
ALTER TABLE users ADD COLUMN target_calories integer NOT NULL DEFAULT 2500;
ALTER TABLE users ADD COLUMN target_protein_g integer NOT NULL DEFAULT 160;
ALTER TABLE users ADD COLUMN target_carbs_g integer NOT NULL DEFAULT 250;
ALTER TABLE users ADD COLUMN target_fats_g integer NOT NULL DEFAULT 70;
ALTER TABLE users ADD COLUMN target_water_ml integer NOT NULL DEFAULT 3000;
