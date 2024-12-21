# Ticketing System

In this repository, a ticketing system for a software support company is implemented.
In this software, **tickets** for a specific **software system** are created by **customers** and handled by **engineers**. A ticket
may only concern one software system. Each engineer is assigned a software system to be responsible for, by the admin. The tickets include 
information on the problem, the dates of creation and closing and can be evaluated by the customer, post-closure. When a ticket 
is created, it is assigned automatically to the most suitable engineer, the one with the least workload,  i.e. who has the least open tickets at 
the time, or, in case of a tie, the one who has resolved the fewest tickets that day. The enginner is responsible for creating **tasks** that align with the objectives of the ticket. Each **task** must be fully completed and verified before the ticket can be marked as closed. The customer and the engineer can discuss on the open ticket. The ticket is closed by the engineer once the issue is resolved.  
Other than registering, the human entities must first login to their account, before carrying out any of their other actions.
The key actions of the human entities in the software, namely Customer, Engineer and Admin, are described below :

A Customer:  
- Can create an account by providing their personal info ( e.g. first name, last name, email, phone).
- Can login to their account using their credentials.
- Can edit any of their personal info, by providing a new value.
- Can delete their own account permanently.
- Can create a **ticket** to request support on a specific **software system** and describe their problem on it.
- Can edit the description given on their open tickets.
- Can comment multiple times on an open ticket.
- Can see a list of their currently open tickets.
- Can assign a score from 0 to 10 on a closed ticket.
- Can receive a list of their closed tickets, in a (optionally) requested time-span.

An Engineer:
- Can create an account by providing their personal info.
- Can login to their account using their credentials.
- Can edit any of their personal info, by providing a new value.
- Can delete their own account permanently.
- Is responsible for **tickets** of one type of **system**. Can work on multiple tickets simultaneously.
- Has to create suitable **tasks** for every ticket that lead to its completion.
- Can mark a **task** as completed.
- Can see a list of their currently open **tickets**.
- Can comment on any of their currently open **tickets**.  
- Can close a **ticket**, after the issue has been resolved.
- Can receive a list of all the **ticket** they have closed, in a (optionally) requested time-span.

The Admin:
- Is unique in the system, but can edit their personal information.
- Can delete the account of both **customers** and **engineers**.
- Can assign a **software system** to an **engineer**.
- Can change the assigned software system of an engineer.
- Can obtain the performance of an **engineer**, i.e. the average score on their closed tickets in a requested time-span.
- Can delete tickets.

Domain Model:
![image](https://github.com/user-attachments/assets/a47a98fe-ef66-495f-8141-7003ef02f84e)




