# 🚀 Project Task Manager - Full Stack Application

## Complete Setup Guide for Frontend + Backend + MySQL

This is a full-stack Task Manager application built with:
- **Frontend**: React + Vite + Tailwind CSS + JavaScript
- **Backend**: Spring Boot 3.2 + Java 21
- **Database**: MySQL 8.0
- **Authentication**: JWT (JSON Web Tokens)

---

## 📁 Project Structure

```
project-task-manager/
├── frontend/                    # React Frontend (this folder in VS Code)
│   ├── src/
│   │   ├── components/          # Reusable UI components
│   │   ├── context/             # React Context (Auth)
│   │   ├── pages/               # Page components
│   │   ├── services/            # API service files
│   │   ├── App.jsx              # Main app with routing
│   │   └── main.jsx             # Entry point
│   ├── index.html
│   └── package.json
│
└── backend/                     # Spring Boot Backend (IntelliJ IDEA)
    ├── src/main/java/com/taskmanager/
    │   ├── config/              # Configuration classes
    │   ├── controller/          # REST Controllers
    │   ├── dto/                 # Data Transfer Objects
    │   ├── entity/              # JPA Entities
    │   ├── exception/           # Exception handling
    │   ├── repository/          # JPA Repositories
    │   ├── security/            # JWT Security
    │   ├── service/             # Business logic
    │   └── TaskManagerApplication.java
    ├── src/main/resources/
    │   └── application.properties
    ├── database/
    │   └── schema.sql           # MySQL schema
    └── pom.xml                  # Maven dependencies
```

---

## 🔧 Prerequisites

1. **Java 21** - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/#java21)
2. **MySQL 8.0+** - Download from [MySQL](https://dev.mysql.com/downloads/mysql/)
3. **Node.js 18+** - Download from [Node.js](https://nodejs.org/)
4. **IntelliJ IDEA** - For backend development
5. **VS Code** - For frontend development

---

## 📊 Step 1: Database Setup (MySQL)

### 1.1 Start MySQL Server
```bash
# Windows
net start mysql

# macOS
brew services start mysql

# Linux
sudo systemctl start mysql
```

### 1.2 Create Database and User

Open MySQL client:
```bash
mysql -u root -p
```

Run these commands:
```sql
-- Create database
CREATE DATABASE taskmanager;

-- Create user
CREATE USER 'taskuser'@'localhost' IDENTIFIED BY 'taskpassword';

-- Grant privileges
GRANT ALL PRIVILEGES ON taskmanager.* TO 'taskuser'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- Exit
EXIT;
```

### 1.3 Verify Setup
```bash
mysql -u taskuser -p taskmanager
# Enter password: taskpassword
# If successful, you're connected!
```

---

## ⚙️ Step 2: Backend Setup (Spring Boot - IntelliJ IDEA)

### 2.1 Create New Project in IntelliJ

1. Open IntelliJ IDEA
2. File → New → Project
3. Select **Spring Initializr**
4. Configure:
   - Name: `task-manager`
   - Language: Java
   - Type: Maven
   - JDK: 21
   - Packaging: Jar
5. Click Next

### 2.2 Add Dependencies
Select these dependencies:
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL Driver
- Lombok
- Validation

### 2.3 Copy Backend Files

Copy all files from the `backend/` folder to your IntelliJ project:

```
Copy backend/pom.xml → Replace project's pom.xml
Copy backend/src/ → Replace project's src/
```

### 2.4 Project Structure in IntelliJ
```
src/main/java/com/taskmanager/
├── TaskManagerApplication.java
├── config/
│   ├── CorsConfig.java
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   └── TaskController.java
├── dto/
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   ├── MessageResponse.java
│   ├── RegisterRequest.java
│   ├── StatusUpdateRequest.java
│   ├── TaskRequest.java
│   └── TaskResponse.java
├── entity/
│   ├── Task.java
│   ├── TaskStatus.java
│   └── User.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository/
│   ├── TaskRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   └── UserDetailsServiceImpl.java
└── service/
    ├── AuthService.java
    └── TaskService.java
```

### 2.5 Configure application.properties

Edit `src/main/resources/application.properties`:
```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/taskmanager?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=taskuser
spring.datasource.password=taskpassword

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
app.jwt.secret=mySecretKeyForJWTTokenGenerationAndValidation12345678901234567890
app.jwt.expiration=86400000

# CORS
app.cors.allowed-origins=http://localhost:5173,http://localhost:3000
```

### 2.6 Run Backend

1. Right-click `TaskManagerApplication.java`
2. Select "Run 'TaskManagerApplication'"
3. Wait for startup message:
   ```
   Task Manager Backend Started Successfully!
   Server running on: http://localhost:8080
   ```

### 2.7 Test Backend API

Using curl or Postman:

```bash
# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

---

## 🎨 Step 3: Frontend Setup (React + Vite - VS Code)

### 3.1 The frontend files are already in this project!

The current project contains all frontend files:
- `src/` - All React components
- `package.json` - Dependencies
- `index.html` - Entry point

### 3.2 Install Dependencies
```bash
npm install
```

### 3.3 Start Development Server
```bash
npm run dev
```

### 3.4 Open in Browser
```
http://localhost:5173
```

---

## 🔌 API Endpoints

### Authentication (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Tasks (Protected - Requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | Get all tasks (paginated) |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create new task |
| PUT | `/api/tasks/{id}` | Update task |
| PATCH | `/api/tasks/{id}/status` | Update task status |
| DELETE | `/api/tasks/{id}` | Delete task |

### Query Parameters for GET /api/tasks
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| page | int | 0 | Page number (0-indexed) |
| size | int | 10 | Items per page |
| status | string | ALL | Filter: TODO, IN_PROGRESS, DONE |
| search | string | - | Search by title |
| sortBy | string | createdAt | Sort field |
| sortDir | string | desc | Sort direction: asc/desc |

---

## 🔐 Authentication Flow

```
1. User registers → POST /api/auth/register
   └── Server creates user with hashed password

2. User logs in → POST /api/auth/login
   └── Server validates credentials
   └── Server generates JWT token
   └── Frontend stores token in localStorage

3. User accesses protected route → GET /api/tasks
   └── Frontend sends: Authorization: Bearer <token>
   └── Server validates token
   └── Server returns data

4. User logs out
   └── Frontend removes token from localStorage
   └── User redirected to login
```

---

## 📝 File Descriptions

### Frontend Files

| File | Description |
|------|-------------|
| `src/main.jsx` | Application entry point, sets up providers |
| `src/App.jsx` | Main component with routing |
| `src/context/AuthContext.jsx` | Authentication state management |
| `src/services/api.js` | Axios instance with interceptors |
| `src/services/authService.js` | Authentication API calls |
| `src/services/taskService.js` | Task CRUD API calls |
| `src/pages/Login.jsx` | Login page component |
| `src/pages/Register.jsx` | Registration page component |
| `src/pages/Dashboard.jsx` | Main dashboard with task list |
| `src/components/Layout.jsx` | Page layout with header |
| `src/components/TaskModal.jsx` | Add/Edit task modal |
| `src/components/DeleteConfirmModal.jsx` | Delete confirmation |
| `src/components/PrivateRoute.jsx` | Route guard for auth |

### Backend Files

| File | Description |
|------|-------------|
| `TaskManagerApplication.java` | Spring Boot entry point |
| `SecurityConfig.java` | Security rules and JWT setup |
| `JwtTokenProvider.java` | JWT generation and validation |
| `JwtAuthenticationFilter.java` | JWT authentication filter |
| `AuthController.java` | Login/Register endpoints |
| `TaskController.java` | Task CRUD endpoints |
| `Task.java` | Task entity (JPA) |
| `User.java` | User entity (JPA + UserDetails) |
| `TaskService.java` | Task business logic |
| `AuthService.java` | Authentication logic |
| `GlobalExceptionHandler.java` | Error handling |

---

## 🧪 Testing the Application

### 1. Start Backend (Port 8080)
```bash
# In IntelliJ - Run TaskManagerApplication
```

### 2. Start Frontend (Port 5173)
```bash
npm run dev
```

### 3. Test Flow
1. Open http://localhost:5173
2. Click "Create one now" to register
3. Fill in: username, email, password
4. Click "Create Account"
5. Login with your credentials
6. You're now on the Dashboard!
7. Click "Add Task" to create tasks
8. Use filters and search
9. Click task status dropdown to change status
10. Edit or delete tasks

---

## ⚠️ Common Issues

### Backend won't start
- Check MySQL is running
- Verify database credentials in application.properties
- Check port 8080 is not in use

### Frontend can't connect to backend
- Ensure backend is running on port 8080
- Check CORS configuration allows localhost:5173
- Look for errors in browser console

### Login fails
- Check backend console for errors
- Verify user exists in database
- Check password is correct

### JWT token invalid
- Token may have expired (24 hours)
- Try logging in again
- Clear localStorage and re-login

---

## 🚀 Production Deployment

### Backend
1. Change `app.jwt.secret` to a secure random string
2. Set `spring.jpa.hibernate.ddl-auto=validate`
3. Use environment variables for secrets
4. Build JAR: `mvn clean package`
5. Run: `java -jar target/task-manager-1.0.0.jar`

### Frontend
1. Update API URL in `src/services/api.js`
2. Build: `npm run build`
3. Deploy `dist/` folder to web server

---

## 📞 Support

If you have issues:
1. Check the console logs (browser + backend)
2. Verify all services are running
3. Check network tab for API errors
4. Review the file comments for understanding

Happy coding! 🎉
