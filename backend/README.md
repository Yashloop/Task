# Task Manager - Spring Boot Backend

## Project Setup Instructions

### Prerequisites

- Java 21
- MySQL 8.0+
- Maven 3.9+
- IntelliJ IDEA (recommended)

### Database Setup

1. Create MySQL database:

```sql
CREATE DATABASE taskmanager;
CREATE USER 'taskuser'@'localhost' IDENTIFIED BY 'taskpassword';
GRANT ALL PRIVILEGES ON taskmanager.* TO 'taskuser'@'localhost';
FLUSH PRIVILEGES;
```

2. Or use the provided SQL file: `database/schema.sql`

### Project Structure

```
backend/
├── src/main/java/com/taskmanager/
│   ├── TaskManagerApplication.java      # Main entry point
│   ├── config/
│   │   ├── CorsConfig.java              # CORS configuration
│   │   └── SecurityConfig.java          # Spring Security + JWT config
│   ├── controller/
│   │   ├── AuthController.java          # Login/Register endpoints
│   │   └── TaskController.java          # Task CRUD endpoints
│   ├── dto/
│   │   ├── LoginRequest.java            # Login request DTO
│   │   ├── LoginResponse.java           # Login response DTO
│   │   ├── RegisterRequest.java         # Register request DTO
│   │   ├── TaskRequest.java             # Task create/update DTO
│   │   └── TaskResponse.java            # Task response DTO
│   ├── entity/
│   │   ├── Task.java                    # Task entity
│   │   ├── User.java                    # User entity
│   │   └── TaskStatus.java              # Status enum
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java  # Global error handling
│   │   └── ResourceNotFoundException.java
│   ├── repository/
│   │   ├── TaskRepository.java          # Task JPA repository
│   │   └── UserRepository.java          # User JPA repository
│   ├── security/
│   │   ├── JwtAuthenticationFilter.java # JWT filter
│   │   ├── JwtTokenProvider.java        # JWT token utility
│   │   └── UserDetailsServiceImpl.java  # Spring Security UserDetails
│   └── service/
│       ├── AuthService.java             # Authentication service
│       └── TaskService.java             # Task business logic
├── src/main/resources/
│   └── application.properties           # Application configuration
└── pom.xml                              # Maven dependencies
```

### Running the Application

1. Import the project into IntelliJ IDEA
2. Configure database in `application.properties`
3. Run `TaskManagerApplication.java`
4. Backend will start on `http://localhost:8080`

### API Endpoints

#### Authentication

- POST `/api/auth/register` - Register new user
- POST `/api/auth/login` - Login and get JWT token

#### Tasks (Protected - Require JWT)

- GET `/api/tasks` - Get all tasks (paginated)
- GET `/api/tasks/{id}` - Get task by ID
- POST `/api/tasks` - Create new task
- PUT `/api/tasks/{id}` - Update task
- PATCH `/api/tasks/{id}/status` - Update task status
- DELETE `/api/tasks/{id}` - Delete task

### Query Parameters for GET /api/tasks

- `page` - Page number (0-indexed)
- `size` - Items per page
- `status` - Filter by status (TODO, IN_PROGRESS, DONE)
- `search` - Search by title
- `sortBy` - Sort field
- `sortDir` - Sort direction (asc/desc)

## Testing
