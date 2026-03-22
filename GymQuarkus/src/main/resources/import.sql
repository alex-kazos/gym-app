-- --- CLEANUP SECTION ---
SET REFERENTIAL_INTEGRITY FALSE;
DELETE FROM attendance_records;
DELETE FROM payments;
DELETE FROM bookings;
DELETE FROM group_sessions;
DELETE FROM group_class_subscriptions;
DELETE FROM subscription;
DELETE FROM group_class;
DELETE FROM trainers;
DELETE FROM rooms;
DELETE FROM register_request;
DELETE FROM members;
DELETE FROM owners;
DELETE FROM gyms;
SET REFERENTIAL_INTEGRITY TRUE;

-- --- CORE ENTITIES ---

-- Owners & Gyms
INSERT INTO gyms (id, name, location) VALUES (1, 'The Iron Gym', 'Athens');
INSERT INTO owners (id, first_name, last_name, email, gym_id) VALUES (1, 'George', 'Smith', 'owner@gym.com', 1);

-- Trainers
INSERT INTO trainers (id, first_name, last_name, email, trainer_type, gym_id) VALUES (1, 'Jack', 'Black', 'jack.black@gym.com', 'GROUP_TRAINER', 1);
INSERT INTO trainers (id, first_name, last_name, email, trainer_type, gym_id) VALUES (2, 'Jane', 'Doe', 'jane.doe@gym.com', 'GROUP_TRAINER', 1);

-- Rooms
INSERT INTO rooms (id, roomName, capacity) VALUES (1, 'Room A', 20);
INSERT INTO rooms (id, roomName, capacity) VALUES (2, 'Room B', 10);

-- Members
INSERT INTO members (id, first_name, last_name, email) VALUES (1, 'Alice', 'Wonderland', 'alice@gym.com');
INSERT INTO members (id, first_name, last_name, email) VALUES (2, 'Bob', 'Builder', 'bob@builder.com');
INSERT INTO members (id, first_name, last_name, email) VALUES (3, 'Charlie', 'Chocolate', 'charlie@factory.com');
INSERT INTO members (id, first_name, last_name, email) VALUES (4, 'Dave', 'Test', 'dave@test.com');

-- Registration Requests
INSERT INTO register_request (id, dateTime, decision_type, member_id) VALUES (1, '2026-01-01 10:00:00', 'ACCEPTED', 1);
INSERT INTO register_request (id, dateTime, decision_type, member_id) VALUES (2, '2026-01-02 11:00:00', 'ACCEPTED', 2);
INSERT INTO register_request (id, dateTime, decision_type, member_id) VALUES (3, '2026-02-01 09:00:00', 'ACCEPTED', 3);
INSERT INTO register_request (id, dateTime, decision_type, member_id) VALUES (4, '2026-03-01 09:00:00', 'ACCEPTED', 4);

-- --- PROGRAM DEFINITIONS (Group Classes) ---
-- Name uses ProgramType enum names
INSERT INTO group_class (id, name, week_day, start_time, capacity, gym_id, trainer_id, room_id) VALUES (1, 'YOGA', 'MONDAY', '09:00:00', 15, 1, 1, 1);
INSERT INTO group_class (id, name, week_day, start_time, capacity, gym_id, trainer_id, room_id) VALUES (2, 'CROSS_TRAINING', 'WEDNESDAY', '18:00:00', 20, 1, 2, 1);
INSERT INTO group_class (id, name, week_day, start_time, capacity, gym_id, trainer_id, room_id) VALUES (3, 'SPINNING', 'FRIDAY', '20:00:00', 10, 1, 2, 2);

-- --- SUBSCRIPTIONS ---
-- Alice (Jan - March)
INSERT INTO subscription (id, start_date, end_date, status, monthly_fee, member_id) VALUES (1, '2026-01-01', '2026-12-31', 'ACTIVE', 50.00, 1);
-- Bob (Jan - March)
INSERT INTO subscription (id, start_date, end_date, status, monthly_fee, member_id) VALUES (2, '2026-01-01', '2026-12-31', 'ACTIVE', 50.00, 2);
-- Charlie (Feb - March)
INSERT INTO subscription (id, start_date, end_date, status, monthly_fee, member_id) VALUES (3, '2026-02-01', '2026-12-31', 'ACTIVE', 50.00, 3);

-- Alice: Yoga (Monthly), CrossFit (Pay-per)
INSERT INTO group_class_subscriptions (id, subscription_type, group_class_id, subscription_id, monthly_fee) VALUES (1, 'GROUP_MONTHLY', 1, 1, 20.00);
INSERT INTO group_class_subscriptions (id, subscription_type, group_class_id, subscription_id, attendance_fee, no_show_fee) VALUES (2, 'PAY_PER_ATTENDANCE', 2, 1, 10.00, 5.00);

-- Bob: Spinning (Monthly)
INSERT INTO group_class_subscriptions (id, subscription_type, group_class_id, subscription_id, monthly_fee) VALUES (3, 'GROUP_MONTHLY', 3, 2, 30.00);

-- Charlie: Yoga (Pay-per), CrossFit (Pay-per)
INSERT INTO group_class_subscriptions (id, subscription_type, group_class_id, subscription_id, attendance_fee, no_show_fee) VALUES (4, 'PAY_PER_ATTENDANCE', 1, 3, 15.00, 7.00);
INSERT INTO group_class_subscriptions (id, subscription_type, group_class_id, subscription_id, attendance_fee, no_show_fee) VALUES (5, 'PAY_PER_ATTENDANCE', 2, 3, 10.00, 5.00);

-- --- SESSIONS, BOOKINGS & ATTENDANCE ---

-- JANUARY (Morning activity)
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (1, '2026-01-05', '09:00:00', 1, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (1, 'CONFIRMED', '2026-01-04 10:00:00', 1, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (1, 'ATTENDED', 'GROUP_CLASS', '2026-01-05 09:05:00', 1, 1);

-- FEBRUARY (Evening activity)
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (2, '2026-02-04', '18:00:00', 2, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (2, 'CONFIRMED', '2026-02-03 10:00:00', 2, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (2, 'ATTENDED', 'GROUP_CLASS', '2026-02-04 18:05:00', 2, 1);

INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (3, '2026-02-06', '19:00:00', 3, 2);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (3, 'CONFIRMED', '2026-02-05 10:00:00', 3, 2);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (3, 'ATTENDED', 'GROUP_CLASS', '2026-02-06 19:05:00', 3, 2);

-- MARCH (Peak Hours Example)
-- Morning Sessions
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (4, '2026-03-02', '08:00:00', 1, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (4, 'CONFIRMED', '2026-03-01', 4, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (4, 'ATTENDED', 'GROUP_CLASS', '2026-03-02 08:05:00', 4, 1);

-- Extra Morning YOGA (adds more YOGA revenue + morning check-ins)
-- Charlie attends Yoga (pay-per) on a morning session
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (10, '2026-03-13', '09:30:00', 1, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (12, 'CONFIRMED', '2026-03-12 10:00:00', 10, 3);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (12, 'ATTENDED', 'GROUP_CLASS', '2026-03-13 09:35:00', 12, 3);

-- Evening Sessions (Peak)
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (5, '2026-03-04', '18:30:00', 2, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (5, 'CONFIRMED', '2026-03-03', 5, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (6, 'CONFIRMED', '2026-03-03', 5, 3);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (5, 'ATTENDED', 'GROUP_CLASS', '2026-03-04 18:35:00', 5, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (6, 'ATTENDED', 'GROUP_CLASS', '2026-03-04 18:40:00', 6, 3);

-- Afternoon Sessions (adds more peak-hours signal)
-- Charlie attends Yoga (pay-per) in the afternoon
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (6, '2026-03-09', '14:00:00', 1, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (7, 'CONFIRMED', '2026-03-08 10:00:00', 6, 3);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (7, 'ATTENDED', 'GROUP_CLASS', '2026-03-09 14:10:00', 7, 3);

-- Alice attends Cross-training in the afternoon, Charlie NO_SHOWs
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (7, '2026-03-11', '16:30:00', 2, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (8, 'CONFIRMED', '2026-03-10 10:00:00', 7, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (9, 'CONFIRMED', '2026-03-10 10:00:00', 7, 3);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (8, 'ATTENDED', 'GROUP_CLASS', '2026-03-11 16:35:00', 8, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (9, 'NO_SHOW', 'GROUP_CLASS', '2026-03-11 16:42:00', 9, 3);

-- Night Sessions (adds more peak-hours signal in the night zone)
-- Bob attends Spinning in the night
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (8, '2026-03-06', '21:15:00', 3, 2);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (10, 'CONFIRMED', '2026-03-05 10:00:00', 8, 2);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (10, 'ATTENDED', 'GROUP_CLASS', '2026-03-06 21:25:00', 10, 2);

-- Cross-training night session for Alice NO_SHOW (affects revenue via no_show_fee)
INSERT INTO group_sessions (id, date, local_time, group_class_id, room_id) VALUES (9, '2026-03-18', '22:05:00', 2, 1);
INSERT INTO bookings (id, booking_status, date_time, group_session_id, member_id) VALUES (11, 'CONFIRMED', '2026-03-17 10:00:00', 9, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (11, 'NO_SHOW', 'GROUP_CLASS', '2026-03-18 22:05:00', 11, 1);

-- Open Gym check-ins (increase peak-hours signal without affecting program revenue)
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (13, 'ATTENDED', 'OPEN_GYM', '2026-03-15 10:25:00', null, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id) VALUES (14, 'ATTENDED', 'OPEN_GYM', '2026-03-16 19:05:00', null, 2);

-- --- PAYMENTS ---

-- JANUARY
-- Alice: 50 (Base) + 20 (Yoga) = 70
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (1, '2026-01-01', 'PAID', 70.00, 1);
-- Bob: 50 (Base) + 30 (Spinning) = 80
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (2, '2026-01-01', 'PAID', 80.00, 2);

-- FEBRUARY
-- Alice: 50 (Base) + 20 (Yoga) + 10 (CrossFit Attended) = 80
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (3, '2026-02-01', 'PAID', 80.00, 1);
-- Bob: 50 (Base) + 30 (Spinning) = 80
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (4, '2026-02-01', 'PAID', 80.00, 2);
-- Charlie: 50 (Base) + 0 (No sessions attended) = 50
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (5, '2026-02-01', 'PAID', 50.00, 3);

-- MARCH
-- Alice: 50 (base) + 20 (Yoga monthly) + 10 (Cross-training attended) + 10 (Cross-training attended) + 5 (Cross-training NO_SHOW) = 95
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (6, '2026-03-01', 'PAID', 95.00, 1);
-- Bob: 50 + 30 = 80
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (7, '2026-03-01', 'PAID', 80.00, 2);
-- Charlie: 50 (base) + 30 (Yoga attended pay-per: 15 + 15) + 10 (Cross-training attended) + 5 (Cross-training NO_SHOW) = 95
INSERT INTO payments (id, billing_month, payment_status, total_amount, member_id) VALUES (8, '2026-03-01', 'PAID', 95.00, 3);

ALTER SEQUENCE IF EXISTS members_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS subscription_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS payments_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS gyms_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS owners_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS trainers_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS rooms_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS register_request_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS group_class_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS group_class_subscriptions_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS group_sessions_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS bookings_seq RESTART WITH 1000;
ALTER SEQUENCE IF EXISTS attendance_records_seq RESTART WITH 1000;