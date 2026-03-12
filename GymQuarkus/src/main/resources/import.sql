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
INSERT INTO owners (id, first_name, last_name, email) VALUES (1, 'George', 'Smith', 'owner@gym.com');
INSERT INTO gyms (id, name, location, owner_id) VALUES (1, 'The Iron Gym', 'Athens', 1);

-- Trainers
INSERT INTO trainers (id, first_name, last_name, email, trainer_type) VALUES (1, 'Jack', 'Black', 'jack.black@gym.com', 'GROUP_TRAINER');
INSERT INTO trainers (id, first_name, last_name, email, trainer_type) VALUES (2, 'Jane', 'Doe', 'jane.doe@gym.com', 'GROUP_TRAINER');

-- Rooms
INSERT INTO rooms (id, room_name, capacity) VALUES (1, 'Room A', 20);
INSERT INTO rooms (id, room_name, capacity) VALUES (2, 'Room B', 10);

-- Members & Registration Requests
INSERT INTO members (id, first_name, last_name, email) VALUES (1, 'Alice', 'Wonderland', 'alice@gym.com');
INSERT INTO register_request (id, date_time, decision, member_id) VALUES (1, CURRENT_TIMESTAMP, 'ACCEPTED', 1);

INSERT INTO members (id, first_name, last_name, email) VALUES (2, 'Bob', 'Builder', 'bob@gym.com');
INSERT INTO register_request (id, date_time, decision, member_id) VALUES (2, CURRENT_TIMESTAMP, 'ACCEPTED', 2);

-- --- PROGRAM DEFINITIONS (Group Classes) ---

-- Yoga (Monday at 10:00)
INSERT INTO group_class (id, program_type, week_day, capacity, gym_id, trainer_id)
VALUES (1, 'YOGA', 'MONDAY', 15, 1, 1);

-- CrossFit (Wednesday at 18:00 - Peak Hour Example)
INSERT INTO group_class (id, program_type, week_day, capacity, gym_id, trainer_id)
VALUES (2, 'CROSSFIT', 'WEDNESDAY', 20, 1, 2);

-- --- SUBSCRIPTIONS & FEES ---

-- Alice's Subscription (Active)
INSERT INTO subscription (id, start_date, end_date, status, monthly_fee, member_id)
VALUES (1, '2026-03-01', '2026-04-01', 'ACTIVE', 50.00, 1);

-- Alice pays flat fee for Yoga, but Pay-Per-Attendance for CrossFit
INSERT INTO group_class_subscriptions (id, dtype, group_class_id, subscription_id, monthly_fee)
VALUES (1, 'GroupMonthly', 1, 1, 20.00);
INSERT INTO group_class_subscriptions (id, dtype, group_class_id, subscription_id, attendance_fee, no_show_fee)
VALUES (2, 'PayPerAttendance', 2, 1, 10.00, 5.00);

-- --- SESSIONS, BOOKINGS & ATTENDANCE ---

-- Session 1: Yoga (Attended)
INSERT INTO group_sessions (id, date, time, group_class_id, room_id) VALUES (1, '2026-03-09', '10:00:00', 1, 1);
INSERT INTO bookings (id, booking_status, local_date_time, group_session_id, member_id) VALUES (1, 'CONFIRMED', '2026-03-08 09:00:00', 1, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id)
VALUES (1, 'ATTENDED', 'GROUP_CLASS', '2026-03-09 10:05:00', 1, 1);

-- Session 2: CrossFit (No-Show - generates No-Show Fee for report)
INSERT INTO group_sessions (id, date, time, group_class_id, room_id) VALUES (2, '2026-03-11', '18:00:00', 2, 2);
INSERT INTO bookings (id, booking_status, local_date_time, group_session_id, member_id) VALUES (2, 'CONFIRMED', '2026-03-10 12:00:00', 2, 1);
INSERT INTO attendance_records (id, attendance_status, attendance_type, date_time, booking_id, member_id)
VALUES (2, 'NOT_ATTENDED', 'GROUP_CLASS', '2026-03-11 18:15:00', 2, 1);

-- --- PAYMENTS ---

-- Alice's Invoice (Base 50 + Yoga 20 + CrossFit NoShow 5 = 75.00)
INSERT INTO payments (id, month, payment_status, total_amount, member_id)
VALUES (1, '2026-03-01', 'PAID', 75.00, 1);

-- Second member who hasn't paid yet
INSERT INTO members (id, first_name, last_name, email) VALUES (2, 'Bob', 'Builder', 'bob@builder.com');
INSERT INTO subscription (id, start_date, end_date, status, monthly_fee, member_id)
VALUES (2, '2026-03-01', '2026-04-01', 'ACTIVE', 50.00, 2);

-- "Peak Hour" session with multiple bookings
INSERT INTO group_sessions (id, date, time, group_class_id, room_id) VALUES (3, '2026-03-11', '18:00:00', 2, 1);
INSERT INTO bookings (id, booking_status, local_date_time, group_session_id, member_id) VALUES (3, 'CONFIRMED', '2026-03-10', 3, 1);
INSERT INTO bookings (id, booking_status, local_date_time, group_session_id, member_id) VALUES (4, 'CONFIRMED', '2026-03-10', 3, 2);

-- Unpaid payment for Bob to test "Amount Due" logic
INSERT INTO payments (id, month, payment_status, total_amount, member_id)
VALUES (2, '2026-03-01', 'PENDING', 50.00, 2);