# Ticketing System

In this repository, a ticketing system for a software support company is implemented.
In this software, **tickets** for a specific **software system** are created by **customers** and handled by **engineers**. A ticket
may only concern one software system. Each engineer is assigned a software system to be responsible for, by the admin. The tickets include 
information on the problem, the dates of creation and closing and can be evaluated by the customer, post-closure. When a ticket 
is created, it is assigned automatically to the most suitable engineer, the one with the least workload,  i.e. who has the least open tickets at 
the time, or, in case of a tie, the one who has resolved the fewest tickets that day. The enginner is responsible for creating **tasks** that align with the objectives of the ticket. Each **task** must be fully completed and verified before the ticket can be marked as closed. The customer and the engineer can discuss on the open ticket. The ticket is closed by the engineer once the issue is resolved.  


Domain Model:
![image](https://github.com/user-attachments/assets/a47a98fe-ef66-495f-8141-7003ef02f84e)

# Microservices Architecture and API Documentation
The system follows a microservices architecture, where functionality is distributed across three separate services. These services are designed according to REST principles and communicate with each other via HTTP requests, exchanging data in JSON format. Each service has its own API for accessing its features. <br> <br>
The system was divided into three microservices: **User Management**, **Ticket Management**, and **Software System Management** based on the separation of concerns and minimizing dependencies between components. The User Management Microservice handles authentication and user-related operations, ensuring scalability and security for user data. The Ticket Management Microservice is dedicated to handling support tickets, tasks, and discussions messages, allowing for independent management of ticket-based operations. Lastly, the Software System Microservice maintains software system details, ensuring that software-related data is managed centrally and efficiently. This division allows each service to scale independently and ensures clear API boundaries.
## Software System Management Microservice
Manages Information about supported Software Systems. <br>
### **Available Endpoints**
![image](https://github.com/user-attachments/assets/54edabdb-829d-434c-8252-99d29b2cad10)

## Ticket Management Microservice
Manages information about support Tickets, Tasks and Discussion Messages. <br>
### **Available Endpoints**
![image](https://github.com/user-attachments/assets/c36e4c18-fa31-4471-a852-26f38e9bd863)

**Microservice Interactions for creating a new Ticket:** <br>
- Calls User Management Microservice to assign the appropriate engineer.
- Calls User Management Microservice to get the customer that created the ticket
- Calls Software System Microservice to verify the existence of the associated software system.
![image](https://github.com/user-attachments/assets/b1493238-0160-4460-89d8-c2c3df05b3df)

## User Management Microservice
Manages User accounts (Customers, Engineers) and supports registration, authentication, and personal data management.
### **Available Endpoints**
![image](https://github.com/user-attachments/assets/c027bef8-1ada-496a-9c07-5b2eb365c502)

## Helper APIs
In this microservices architecture, several key technologies were implemented to enhance observability, resilience, and interoperability. Each microservice is documented using OpenAPI for clear and standardized API specifications. We integrated the MicroProfile Metrics API to expose runtime metrics and the Fault Tolerance API to ensure system reliability, applying timeouts and circuit breakers to manage communication between services. Additionally, we set up Jaeger UI to collect and visualize distributed tracing data through OpenTelemetry, enabling deep insights into service interactions and performance.
<br>
<br>
Example trace from the POST request to create a new ticket:
![image](https://github.com/user-attachments/assets/bc5d9a97-4969-4fb6-ab87-c9e49c2e8f7e)


## Docker and Kubernetes
Application architecture leverages containerization and orchestration technologies to deliver a robust microservices platform. Each microservice (User, Ticket, and Software System) is individually dockerized, encapsulating its dependencies and runtime environment for consistent deployment across environments. Then Kubernetes (K8S) is used to orchestrate this container ecosystem, managing service discovery, load balancing, and scaling. As illustrated in our architecture diagram, K8S exposes each microservice through dedicated NodePorts, with load balancers directing traffic to the appropriate service. External users access the system through mapped local host ports (30083, 30082, 30081, 30086), while internal communication occurs through the service mesh. Jeager provides distributed tracing capabilities, collecting telemetry data via port 4317 from all microservices. This containerized approach ensures deployment consistency, simplified scaling, and efficient service management across the entire application stack.
<br>
<br>
Kubernetes Deployment Schema:
![image](https://github.com/user-attachments/assets/4059e9a4-15b4-4fb9-889a-df11aa416fca)

