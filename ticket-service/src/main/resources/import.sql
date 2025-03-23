-- Cleanup the database (delete all data)
DELETE FROM discussion_messages;
DELETE FROM tasks;
DELETE FROM tickets;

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

