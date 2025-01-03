-- Cleanup the database (delete all data)
DELETE FROM discussion_messages;
DELETE FROM tasks;
DELETE FROM tickets;
DELETE FROM users;
DELETE FROM softwaresystems;

-- Insert Admin
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10001, 'ADMIN', 'BobTheAdmin', 'AdminFamilyName', 'admin@mail.com', 'admin', 'adminPassword9578453');

-- Insert Customers
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10002,'CUSTOMER', 'Bob', 'Brown', 'Bob@mail.com', 'BobTheUser', 'BobSecurePw');
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10003,'CUSTOMER', 'George', 'Ross', 'George@mail.com', 'GeorgeR', 'BetterPw');

-- Insert Software Systems
INSERT INTO softwaresystems (id, system_name) VALUES (10001,'Ubuntu');
INSERT INTO softwaresystems (id,system_name) VALUES (10002,'Windows 7');

-- Insert Engineers
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10004,'ENGINEER', 'Nikos', 'Smith', 'Nikos@mail.com', 'Nikos1', 'Nikospass', 10001, 5.4, 75);
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10005,'ENGINEER', 'Thanos', 'Lock', 'Thanos@mail.com', 'Thanos2', 'Thanospassword1', 10002, 8.2, 122);
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10006,'ENGINEER', 'George', 'Mathers', 'gmathers@mail.com', 'Mathers3', 'Georgepassword1', 10002, 8.4, 105);

-- Insert Tickets
INSERT INTO tickets (id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES (2001, '2024-12-28 12:00:00', NULL, 'System crash on startup', TRUE, NULL, 10002, 10001, 10004);
INSERT INTO tickets (id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES (2002, '2024-12-23 12:00:00', '2024-12-28 12:00:00', 'Login issues after update', FALSE, 8, 10003, 10002, 10005);
INSERT INTO tickets (id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES (2003, '2024-12-23 12:00:00', '2024-12-30 12:00:00', 'Crashes after update', FALSE, 4, 10003, 10002, 10005);
INSERT INTO tickets (id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES (2004, '2024-12-23 12:02:00', '2024-12-28 12:02:00', 'Cannot find folders after update', TRUE, 0, 10003, 10002, 10005);
INSERT INTO tickets (id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES (2005, '2024-12-23 12:00:00', '2024-12-28 12:00:00', 'Issues in drivers', FALSE, NULL, 10003, 10002, 10006);

-- Insert Tasks for Ticket 1
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3001, 'Analyze system logs', FALSE, 2001);
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3002, 'Check memory usage and allocation', FALSE, 2001);
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3003, 'Diagnose system crash cause', FALSE, 2001);

-- Insert Tasks for Ticket 2
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3004, 'Check authentication system', TRUE, 2002);
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3005, 'Verify database connections', TRUE, 2002);
INSERT INTO tasks (id, description, is_completed, ticket_id)
VALUES (3006, 'Fix login system bugs', TRUE, 2002);

-- Insert Discussion Messages for tickets 1,2
INSERT INTO discussion_messages (id, content, sent_time, ticket_id, user_id)
VALUES (4001, 'System crash occurs when booting', '2024-12-26 12:00:00', 2001, 10002);
INSERT INTO discussion_messages (id, content, sent_time, ticket_id, user_id)
VALUES (4002, 'Analyzing logs. Found memory leak.', '2024-12-27 12:00:00', 2001, 10005);
INSERT INTO discussion_messages (id, content, sent_time, ticket_id, user_id)
VALUES (4003, 'Issue resolved by updating drivers.', '2024-12-28 12:00:00', 2002, 10004);

