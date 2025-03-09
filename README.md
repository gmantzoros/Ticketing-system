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

# Microservices Architecture and API Documentation
The system follows a microservices architecture, where functionality is distributed across three separate services. These services are designed according to REST principles and communicate with each other via HTTP requests, exchanging data in JSON format. Each service has its own API for accessing its features. <br> <br>
The system was divided into three microservices: **User Management**, **Ticket Management**, and **Software System Management** based on the separation of concerns and minimizing dependencies between components. The User Management Microservice handles authentication and user-related operations, ensuring scalability and security for user data. The Ticket Management Microservice is dedicated to handling support tickets, tasks, and discussions messages, allowing for independent management of ticket-based operations. Lastly, the Software System Microservice maintains software system details, ensuring that software-related data is managed centrally and efficiently. This division allows each service to scale independently and ensures clear API boundaries.
## Software System Management Microservice
Manages Information about supported Software Systems. <br>
### **GET /softwareSystem**
**Description:** Retrieves all software systems.  
**Response:**
- **200:** Returns a list of all software systems.

### **GET /softwareSystem/{id}**
**Description:** Retrieves a specific software system by ID.  
**Response:**
- **200:** Returns the software system with its details.
- **400:** ID is invalid.
- **404:** Software system with ID does not exist.

### **POST /softwareSystem**
**Description:** Creates a new software system.  
**Request Body:**
```json
{ "name": "mySystemName" }
```
**Response:**
- **201:** Software system created successfully.
- **400:** Name is null or empty or a software system with the same name already exists.

### **PUT /softwareSystem/{id}**
**Description:** Updates the name of a software system by ID.  
**Request Body:**
```json
{ "name": "myNewSystemName" }
```
**Response:**
- **204:** Software system updated successfully.
- **400:** ID or new name is either null or invalid.
- **404:** A software system with the requested ID does not exist.

### **DELETE /softwareSystem/{id}**
**Description:** Deletes a software system with the provided ID.  
**Response:**
- **204:** Software system deleted successfully.
- **400:** The ID is null or invalid.
- **404:** A software system with the requested ID does not exist.

## Ticket Management Microservice
Manages information about support Tickets, Tasks and Discussion Messages. <br>
### **POST /ticket**
**Description:** Creates a new ticket.
**Request Body:**
```json
{ "description": "my problem", "softwareSystem": "my system","customer": "BobTheUser" }
```
**Response:**
- **201:** Ticket created successfully.
- **400:** The description or the softwareSystem is null.
- **404:** The specified softwareSystem does not exist. <br>

**Microservice Interactions:** <br>
- Calls User Management Microservice to assign the appropriate engineer.
- Calls User Management Microservice to get the customer that created the ticket
- Calls Software System Microservice to verify the existence of the associated software system.
![image](https://github.com/user-attachments/assets/b1493238-0160-4460-89d8-c2c3df05b3df)




### **PUT /ticket/{id}**
**Description:** Updates a ticket's description.  
**Request Body:**
```json
{ "description": "my new problem" }
```
**Response:**
- **204:** Ticket description updated successfully.
- **404:** Ticket with ID does not exist.


### **GET /ticket/{ticketId}**
**Description:** Retrieves details of a ticket by ID.   
**Response:**
- **200:** Returns ticket details in JSON format.
- **404:** If ticket with ticketId does not exist.

### **GET /ticket/customer/{customerId}/open**
**Description:** Retrieves all open tickets for a specific customer.
**Response:**
- **200:** Returns a list of open tickets for the customer with customerId.
- **404:** If customer with customerId does not exist.

**Microservice Interaction:** <br>
- Calls User Management Microservice to get the customer details.

### **GET /ticket/customer/{customerId}/closed**
**Description:** Retrieves all closed tickets for a specific customer.  
**Response:**
- **200:** Returns a list of closed tickets for the customer.
- **404:** If customer with customerId does not exist.

**Microservice Interactions:** <br>
- Calls User Management Microservice to get the customer details.

### **GET /ticket/engineer/{engineerId}/open**
**Description:** Retrieves all open tickets for a specific engineer.  
**Response:**
- **200:** Returns a list of open tickets for the engineer.
- **404:** If engineer with engineerId does not exist.

**Microservice Interactions:** <br>
- Calls User Management Microservice to get the engineer details.

### **GET /ticket/engineer/{engineerId}/closed**
**Description:** Retrieves all closed tickets for a specific engineer.  
**Response:**
- **200:** Returns a list of closed tickets for the engineer.
- **404:** If engineer with engineerId does not exist.

**Microservice Interactions:** <br>
- Calls User Management Microservice to get the engineer details.

### **POST /ticket/{ticketId}/review**
**Description:** Submits a review for a ticket.  
**Request Body:**
```json
{ "rating": 3 }
```
**Response:**
- **204:** Review submitted successfully.
- **400:** The ticket is still open or the ticket ID is invalid.
- **404:** The ticket ID does not exist.

### **POST /ticket/{ticketId}/message/{userId}**
**Description:** Adds a message, from a user, concerning a ticket.  
**Request Body:**
```json
{ "messageContent": "my message" }
```
**Response:**
- **201:** Message added successfully.
- **400:** The messageContent is null or empty.
- **404:** A ticket with ticketId or a user with userId does not exist.

**Microservice Interactions:** <br>
- Calls User Management Microservice to verify the user’s identity.


### **GET /ticket/{ticketId}/discussion**
**Description:** Retrieves all messages in the discussion thread of a ticket.  
**Response:**
- **200:** Returns a JSON object with discussion messages.
- **404:** The ticket ID does not exist.

### **GET /ticket/{ticketId}/task**
**Description:** Retrieves all tasks associated with a ticket.  
**Response:**
- **200:** Returns a list of tasks for the specified ticket.
- **404:** The ticket ID does not exist.

### **POST /ticket/{ticketId}/task/{prerequisiteTaskId}**
**Description:** Creates a new task for a ticket. Use `/null` for prerequisiteTaskId if none.  
**Response:**
- **201:** Task created successfully, with or without prerequisites.

### **PUT /ticket/{ticketId}/task/{taskId}/complete**
**Description:** Marks a task as completed.  
**Response:**
- **204:** Task marked as complete.

### **PUT /ticket/{ticketId}/close**
**Description:** Closes a ticket.  
**Response:**
- **204:** Ticket closed successfully.
- **400:** If the ticket is already closed.
- **404:** If the ticket does not exist.

### **DELETE /ticket/{ticketId}**
**Description:** Deletes a ticket by ID.  
**Response:**
- **204:** Ticket deleted successfully.
- **404:** If ticket with ticketId does not exist.

## User Resource
Manages User accounts (Customers, Engineers, Administrators) and supports registration, authentication, and personal data management.
### **POST /user/customer**
**Description:** Creates a new customer user. Email must be in `myMail@maildomain.identifier` format. Password must have at least one capital letter, one number, and be 8-20 characters long.  
**Request Body:**
```json
{ "name": "John Doe", "email": "john@example.com", "username": "john123", "password": "securepass" }
```
**Response:**
- **201:** Customer created successfully.
- **400:** If any of the provided info is null or invalid.

### **POST /user/engineer**
**Description:** Creates a new engineer user. Email must be in `myMail@maildomain.identifier` format. Password must have at least one capital letter, one number, and be 8-20 characters long.  
**Request Body:**
```json
{ "name": "Jane Doe", "email": "jane@example.com", "username": "jane123", "password": "securepass", "softwareSystem": "mySystem" }
```
**Response:**
- **201:** Engineer created successfully.
- **400:** If any of the provided info is null or invalid.

### **PUT /customer/{userId}**
**Description:** Updates customer information.  
**Request Body:**
```json
{ "name": "New Name", "email": "newemail@example.com", "username": "newusername", "password": "newpassword" }
```
**Response:**
- **204:** User updated successfully.
- **400:** If any of the provided info is null or invalid.
- **404:** If the user with userID does not exist.

### **PUT /engineer/{userId}**
**Description:** Updates engineer information.  
**Request Body:**
```json
{ "name": "New Name", "email": "newemail@example.com", "username": "newusername", "password": "newpassword" }
```
**Response:**
- **204:** User updated successfully.
- **400:** If any of the provided info is null or invalid.
- **404:** If the user with userID does not exist.

### **PUT /user/engineer/{engId}/softSystem/{softwareSystemId}**
**Description:** Updates the software system assignment for an engineer.  
**Response:**
- **204:** Engineer's software system updated successfully.
- **400:** SoftwareSystemId or engId are invalid.
- **404:** Software system with softwareSystemId or engineer with engID does not exist.

**Microservice Interactions:** <br>
- Calls Software System Microservice to get the Software System details to assign to the engineer.

### **GET /user/engineer/assigned{softSystemId}**
**Description:** Retrieves all the engineers assigned to this Software System.  
**Response:**
- **200:** Returns a list of all the assigned engineers.
- **404:** The softSystem Id does not exist.

### **GET /user/engineer/{EngineerId}/performance**
**Description:** Retrieves performance metrics for a specific engineer.   
**Response:**
- **200:** Returns performance data for the engineer.
- **404:** Engineer with EngineerId does not exist.

**Microservice Interactions:** <br>
- Calls Ticket Microservice to obtain details about the closed tickets of the selected engineer to calculate performance.

### **POST /user/login**
**Description:** Logs in a user.  
**Request Body:**
```json
{"username": "username", "password": "password" }
```
**Response:**
- **200:** User exists and is logged in.
- **400:** Null userName or Password.
- **404:** User with those credentials does not exist.

### **DELETE /user/engineer/{engId}**
**Description:** Deletes an engineer by ID.  
**Response:**
- **204:** Engineer deleted successfully.
- **400:** EngId is invalid.
- **404:** Engineer with engId does not exist.

**Microservice Interactions:** <br>
- Calls the Ticket Microservice to set the engineer field as null in all the tickets and discussion messages of the deleted engineer.

### **DELETE /user/customer/{custId}**
**Description:** Deletes a customer by ID.  
**Response:**
- **204:** Customer deleted successfully.
- **400:** CustId is invalid.
- **404:** Customer with custId does not exist.

**Microservice Interactions:** <br>
- Calls Ticket Microservice to set the customer field as null in all the tickets and discussion messages of the deleted customer.
