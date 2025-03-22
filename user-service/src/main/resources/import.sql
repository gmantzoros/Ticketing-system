-- Cleanup the database (delete all data)
DELETE FROM users;

-- Insert Admin
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10001, 'ADMIN', 'BobTheAdmin', 'AdminFamilyName', 'admin@mail.com', 'admin', 'adminPassword9578453');

-- Insert Customers
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10002,'CUSTOMER', 'Bob', 'Brown', 'Bob@mail.com', 'BobTheUser', 'BobSecurePw');
INSERT INTO users (id, type, first_name, last_name, email, user_name, password)
VALUES (10003,'CUSTOMER', 'George', 'Ross', 'George@mail.com', 'GeorgeR', 'BetterPw');


-- Insert Engineers
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10004,'ENGINEER', 'Nikos', 'Smith', 'Nikos@mail.com', 'Nikos1', 'Nikospass', 10001, 5.4, 75);
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10005,'ENGINEER', 'Thanos', 'Lock', 'Thanos@mail.com', 'Thanos2', 'Thanospassword1', 10002, 8.2, 122);
INSERT INTO users (id,type, first_name, last_name, email, user_name, password, software_system_id, rating, solved_tickets)
VALUES (10006,'ENGINEER', 'George', 'Mathers', 'gmathers@mail.com', 'Mathers3', 'Georgepassword1', 10002, 8.4, 105);