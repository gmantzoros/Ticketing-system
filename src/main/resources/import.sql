-- Cleanup the database (delete all data)
DELETE FROM discussion_messages;
DELETE FROM tasks;
DELETE FROM tickets;
DELETE FROM users;
DELETE FROM softwaresystems;

-- Insert Admin
INSERT INTO users (user_id, first_name, last_name, email, user_name, password, dtype)
VALUES (1, 'BobTheAdmin', 'AdminFamilyName', 'admin@mail.com', 'admin', 'adminPassword9578453', 'Admin');

-- Insert Customers
INSERT INTO users (user_id, first_name, last_name, email, user_name, password, dtype)
VALUES 
    (2, 'Bob', 'Brown', 'Bob@mail.com', 'BobTheUser', 'BobSecurePw', 'Customer'),
    (3, 'George', 'Ross', 'George@mail.com', 'GeorgeR', 'BetterPw', 'Customer');

-- Insert Software Systems
INSERT INTO softwaresystems (system_id, name)
VALUES 
    (1, 'Ubuntu'),
    (2, 'Windows 7');

-- Insert Engineers
INSERT INTO users (user_id, first_name, last_name, email, user_name, password, dtype, system_id, rating, response_time, tickets_resolved)
VALUES 
    (4, 'Nikos', 'Smith', 'Nikos@mail.com', 'Nikos1', 'Nikospass', 'Engineer', 1, 5.4, 45, 75),
    (5, 'Thanos', 'Lock', 'Thanos@mail.com', 'Thanos2', 'Thanospassword1', 'Engineer', 2, 8.2, 35, 122);

-- Insert Tickets
INSERT INTO tickets (ticket_id, created_time, closed_time, description, is_open, review_score, customer_id, software_system_id, engineer_id)
VALUES 
    (1, NOW(), NULL, 'System crash on startup', TRUE, NULL, 2, 1, 4), -- Ticket 1
    (2, NOW() - INTERVAL 5 DAY, NOW(), 'Login issues after update', FALSE, 8, 3, 2, 5); -- Ticket 2

-- Insert Tasks for Ticket 1
INSERT INTO tasks (task_id, description, is_completed, ticket_id)
VALUES 
    (1, 'Diagnose system crash cause', FALSE, 1), -- Diagnosis Task
    (2, 'Analyze system logs', FALSE, 1),         -- Logs Analysis Task
    (3, 'Check memory usage and allocation', FALSE, 1); -- Memory Check Task

-- Insert Task Dependencies for Ticket 1
-- Diagnosis Task has dependencies on Logs Analysis Task and Memory Check Task
INSERT INTO task_dependencies (task_id, dependency_id)
VALUES 
    (1, 2), -- Diagnosis depends on Logs Analysis
    (1, 3); -- Diagnosis depends on Memory Check

-- Insert Tasks for Ticket 2
INSERT INTO tasks (task_id, description, is_completed, ticket_id)
VALUES 
    (4, 'Check authentication system', TRUE, 2), -- Auth Check Task
    (5, 'Verify database connections', TRUE, 2), -- DB Connection Task
    (6, 'Fix login system bugs', TRUE, 2);       -- Fix Login Task

-- Insert Task Dependencies for Ticket 2
-- Fix Login Task has dependencies on Auth Check Task and DB Connection Task
INSERT INTO task_dependencies (task_id, dependency_id)
VALUES 
    (6, 4), -- Fix Login depends on Auth Check
    (6, 5); -- Fix Login depends on DB Connection

-- Insert Discussion Messages
INSERT INTO discussion_messages (message_id, content, timestamp, ticket_id, user_id)
VALUES 
    (1, 'System crash occurs when booting', NOW() - INTERVAL 2 DAY, 1, 2), -- From Customer 1
    (2, 'Analyzing logs. Found memory leak.', NOW() - INTERVAL 1 DAY, 1, 4), -- From Engineer 1
    (3, 'Issue resolved by updating drivers.', NOW(), 2, 5); -- From Engineer 2
