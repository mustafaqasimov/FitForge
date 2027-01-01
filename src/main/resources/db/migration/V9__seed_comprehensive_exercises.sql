INSERT INTO exercises (slug, name, muscle_group, equipment, difficulty, primary_cue) VALUES
-- Chest
('ex_decline_bench', 'Decline Barbell Bench Press', 'Chest', 'Barbell', 'Intermediate', 'Tuck shoulder blades, lower bar to lower chest and press smoothly.'),
('ex_cable_crossover', 'High-to-Low Cable Crossover', 'Chest', 'Cable', 'Beginner', 'Step forward with a slight lean and squeeze lower chest at the bottom.'),
('ex_pec_deck', 'Pec Deck Machine Fly', 'Chest', 'Machine', 'Beginner', 'Keep elbows slightly bent at chest height and bring handles together.'),
('ex_incline_machine_press', 'Incline Chest Press Machine', 'Chest', 'Machine', 'Beginner', 'Drive through upper chest while keeping shoulders pinned back.'),
('ex_pushup', 'Push-Up', 'Chest', 'Bodyweight', 'Beginner', 'Keep body in a straight plank line and lower chest near the floor.'),

-- Back
('ex_tbar_row', 'T-Bar Row', 'Back', 'Barbell', 'Intermediate', 'Hinge at hips with flat back and pull weight into lower chest.'),
('ex_wide_lat_pulldown', 'Wide-Grip Lat Pulldown', 'Back', 'Cable', 'Beginner', 'Lead with elbows down toward hips and avoid leaning too far back.'),
('ex_straight_arm_pulldown', 'Straight-Arm Cable Pulldown', 'Back', 'Cable', 'Beginner', 'Keep arms nearly straight and sweep bar to thighs using your lats.'),
('ex_machine_row', 'Chest-Supported Machine Row', 'Back', 'Machine', 'Beginner', 'Press chest into pad and pull shoulder blades together smoothly.'),
('ex_back_extension', 'Hyperextension (Lower Back)', 'Back', 'Bodyweight', 'Beginner', 'Hinge at the hips and extend torso to neutral without over-arching.'),

-- Shoulders
('ex_arnold_press', 'Arnold Dumbbell Press', 'Shoulders', 'Dumbbell', 'Intermediate', 'Rotate palms from facing you to facing forward as you press overhead.'),
('ex_cable_lateral_raise', 'Cable Lateral Raise', 'Shoulders', 'Cable', 'Beginner', 'Sweep arm out to the side until shoulder height with constant tension.'),
('ex_upright_row', 'EZ-Bar Upright Row', 'Shoulders', 'Barbell', 'Intermediate', 'Pull bar close to torso leading with elbows to shoulder height.'),
('ex_db_shrug', 'Dumbbell Shrug', 'Shoulders', 'Dumbbell', 'Beginner', 'Elevate traps straight up toward ears and pause for 1 second at top.'),
('ex_machine_shoulder_press', 'Machine Shoulder Press', 'Shoulders', 'Machine', 'Beginner', 'Press handles overhead without flaring ribs or shrugging traps.'),

-- Arms
('ex_preacher_curl', 'Preacher Curl', 'Arms', 'Barbell', 'Beginner', 'Keep upper arms flat on pad and curl without swinging.'),
('ex_cable_bicep_curl', 'Cable Bicep Curl', 'Arms', 'Cable', 'Beginner', 'Pin elbows at sides and squeeze biceps at the top of each rep.'),
('ex_concentration_curl', 'Concentration Curl', 'Arms', 'Dumbbell', 'Beginner', 'Brace elbow against inner thigh and curl with strict control.'),
('ex_rope_tricep_pushdown', 'Rope Triceps Pushdown', 'Arms', 'Cable', 'Beginner', 'Flare rope ends apart at the bottom for full triceps contraction.'),
('ex_close_grip_bench', 'Close-Grip Bench Press', 'Arms', 'Barbell', 'Intermediate', 'Grip shoulder-width apart and keep elbows tucked close to torso.'),
('ex_tricep_dip_machine', 'Seated Triceps Dip Machine', 'Arms', 'Machine', 'Beginner', 'Keep torso upright and press handles down until arms lock.'),

-- Legs
('ex_bulgarian_split_squat', 'Bulgarian Split Squat', 'Legs', 'Dumbbell', 'Intermediate', 'Keep torso slightly leaned forward and drive through front heel.'),
('ex_hack_squat', 'Hack Squat', 'Legs', 'Machine', 'Intermediate', 'Place feet shoulder-width and control depth to protect knees.'),
('ex_hip_thrust', 'Barbell Hip Thrust', 'Legs', 'Barbell', 'Intermediate', 'Drive through heels, tuck chin, and squeeze glutes at full lockout.'),
('ex_lying_leg_curl', 'Lying Leg Curl', 'Legs', 'Machine', 'Beginner', 'Keep hips flat on pad and curl heels toward glutes.'),
('ex_seated_calf_raise', 'Seated Calf Raise', 'Legs', 'Machine', 'Beginner', 'Stretch calves fully at bottom and press smoothly onto balls of feet.'),
('ex_goblet_squat', 'Goblet Squat', 'Legs', 'Dumbbell', 'Beginner', 'Hold dumbbell at chest, keep chest proud and squat between knees.'),

-- Core
('ex_ab_wheel', 'Ab Wheel Rollout', 'Core', 'Bodyweight', 'Intermediate', 'Brace abs tight and roll forward without letting lower back sag.'),
('ex_russian_twist', 'Russian Twist', 'Core', 'Dumbbell', 'Beginner', 'Lean back slightly with braced core and rotate shoulders side to side.'),
('ex_bicycle_crunch', 'Bicycle Crunch', 'Core', 'Bodyweight', 'Beginner', 'Rotate opposite shoulder toward knee with controlled tempo.'),

-- Full Body
('ex_kettlebell_swing', 'Dumbbell / Kettlebell Swing', 'Full Body', 'Dumbbell', 'Intermediate', 'Snap hips forward explosively while keeping arms relaxed.'),
('ex_clean_and_press', 'Barbell Clean & Press', 'Full Body', 'Barbell', 'Advanced', 'Explode through hips to rack bar at shoulders, then press overhead.'),
('ex_burpee', 'Burpee', 'Full Body', 'Bodyweight', 'Beginner', 'Drop smoothly into push-up position, snap feet back and jump.')
ON CONFLICT (slug) DO NOTHING;
