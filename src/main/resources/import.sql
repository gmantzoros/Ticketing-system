-- Cleanup the database (delete all data)
DELETE FROM discussion_messages;
DELETE FROM tasks;
DELETE FROM tickets;
DELETE FROM users;
DELETE FROM softwaresystems;

-- Insert Admin
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (1, 'ADMIN', 'BobTheAdmin', 'AdminFamilyName', 'admin@mail.com', 'admin', 'adminPassword9578453');

-- Insert Customers
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (2,'CUSTOMER', 'Bob', 'Brown', 'Bob@mail.com', 'BobTheUser', 'BobSecurePw');
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (3,'CUSTOMER', 'George', 'Ross', 'George@mail.com', 'GeorgeR', 'BetterPw');

-- Insert Software Systems
INSERT INTO softwaresystems (id, system_name) VALUES (1,'Ubuntu');
INSERT INTO softwaresystems (id,system_name) VALUES (2,'Windows 7');

-- Insert Engineers
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (4,'ENGINEER', 'Nikos', 'Smith', 'Nikos@mail.com', 'Nikos1', 'Nikospass', 1, 5.4, 75);
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (5,'ENGINEER', 'Thanos', 'Lock', 'Thanos@mail.com', 'Thanos2', 'Thanospassword1', 2, 8.2, 122);