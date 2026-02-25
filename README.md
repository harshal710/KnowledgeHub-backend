# KnowledgeHub – Backend API

Spring Boot REST API powering the KnowledgeHub platform.  
Handles authentication, article management, AI-assisted content endpoints, and secure JWT-based access control.


# Approach

---------------------------------------------
## Architecture Overview
---------------------------------------------

The backend follows a clean layered architecture:

Controller → Service → Repository → Database

### Layers

- **Controller Layer**
  - Handles HTTP requests and responses
  - Validates input using DTOs
  - Delegates logic to service layer

- **Service Layer**
  - Contains business logic
  - Handles validation and authorization checks
  - Coordinates between repository and other services

- **Repository Layer**
  - Uses Spring Data JPA
  - Provides database interaction
  - Custom queries for search and pagination

- **Security Layer**
  - JWT-based stateless authentication
  - Custom authentication filter
  - Role-based access control

- **DTO Layer**
  - Separates entity models from API contracts
  - Prevents exposing database schema directly


---------------------------------------------
## Folder Structure
---------------------------------------------

```
com.knowledge.platform
│
├── controller
├── service
├── repository
├── model
├── dto
├── security
├── exception
└── config
```

---------------------------------------------
## Key Design Decisions
---------------------------------------------

- Implemented JWT authentication instead of session-based auth for scalability
- Used DTO pattern to maintain clean API contracts
- Implemented Global Exception Handling
- Used Pagination and search with Spring Data JPA
- Used enum-based Category and Status for type safety
- Designed AI service abstraction to allow future real AI integration

The application is stateless and structured for maintainability and scalability.

---------------------------------------------
# API Endpoints
---------------------------------------------
Base URL:
http://localhost:8080/api


## Authentication APIs

---

### Register User
POST /api/auth/signup

Request Body:
{
  "username": "harshal",
  "email": "harshal@example.com",
  "password": "password123"
}

---

### Login

POST /api/auth/login

Response:
{
  "token": "JWT_TOKEN",
  "type": "Bearer",
  "id": 1,
  "username": "harshal",
  "email": "harshal@example.com",
  "role": "USER"
}

---

##  Article APIs

### Create Article (Authenticated)
POST /api/articles
Authorization: Bearer <token>

---

### Update Article (Author Only)

PUT /api/articles/{id}
Authorization: Bearer <token>

---

### Delete Article (Author Only)

DELETE /api/articles/{id}
Authorization: Bearer <token>

---

### Get Single Article

GET /api/articles/{id}

---

### Get Published Articles (Pagination + Search + Filter)

GET /api/articles?page=0&size=9&category=TECH&search=react

Query Parameters:
- page (int)
- size (int)
- category (optional)
- search (optional)

---

### Get Articles by Logged-in User

GET /api/articles/user/{userId}
Authorization: Bearer <token>

---

## AI APIs

### Improve Content

POST /api/ai/improve

Request:
{
  "content": "Article content here",
  "mode": "clarity"
}

Modes:
- clarity
- grammar
- concise

---

### Generate Summary
POST /api/ai/summary

---

### Suggest Title
POST /api/ai/title

---

### Suggest Tags
 
POST /api/ai/tags
 
---------------------------------------------
# AI Usage
---------------------------------------------

AI tools were used strictly as a development assistant, not as a primary code generator.

### Tools Used:
- ChatGPT
- GitHub Copilot

### Where AI Helped:

- Drafting initial JWT utility structure
- Suggesting improvements in exception handling
- Reviewing JPA query patterns
- Improving naming conventions
- Exploring refactoring ideas

### What Was Implemented and Verified Manually:

- Security configuration manually validated
- JWT filter logic manually reviewed and debugged
- Database schema and entity relationships designed independently
- Authorization checks written and tested manually
- Pagination and search queries tested and optimized manually
- Exception handling structured and validated independently

AI was primarily used to accelerate boilerplate creation and explore alternative approaches.  
Final architecture and implementation decisions were made independently.


---------------------------------------------
# Setup Instructions
---------------------------------------------

## Prerequisites

- Java 21
- Maven
- MySQL 8+
- IDE (VS Code)


---------------------------------------------
## Environment Configuration
---------------------------------------------

Update `application.properties`:

 
spring.datasource.url=jdbc:mysql://localhost:3306/knowledge_platform
spring.datasource.username=username
spring.datasource.password=password

app.jwt.secret=your_base64_secret
app.jwt.expiration=86400000
 

---
