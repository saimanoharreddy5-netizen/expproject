# EduPortal - Java Backend Developer Teaching Guide

## About This Document
This document is your SINGLE SOURCE OF TRUTH throughout the project.
It survives context compaction. Always reference this first.
Update the Phase Status section as each phase completes.

---

## Project Overview
**EduPortal** - A microservices-based Education Management System.
Think: Udemy/Coursera backend clone. Students enroll in courses, instructors create content, progress is tracked.

**Why this project?** - It covers EVERY concept a 3+ year Java backend dev must know.

---

## Architecture (ASCII)

```
                        [Client / Postman]
                               |
                        [API GATEWAY :8080]
                        JWT Validation + Routing
                               |
            ┌──────────────────┼──────────────────┐
            |                  |                  |
    [User Service :8081] [Course Service :8082] [Enrollment Service :8083]
    - Register/Login     - Categories           - Enroll Students
    - JWT Issue          - Courses              - Track Progress
    - User Profiles      - Modules              - Kafka Producer
    - MySQL (edu_users)  - Lessons              - MySQL (edu_enrollments)
                         - Redis Cache
                         - MySQL (edu_courses)
                               
                        [Notification Service :8084]
                        - Kafka Consumer
                        - Process enrollment events

    Infrastructure:
    [MySQL :3306] [Redis :6379] [Kafka :9092] [Zookeeper :2181]
```

---

## Technology Stack (What You Claim in Resume)

| Technology        | Where Used                         | Interview Topic                          |
|-------------------|-------------------------------------|------------------------------------------|
| Java 17           | All services                        | Records, text blocks, sealed classes     |
| Spring Boot 3.2   | All services                        | Auto-config, starters, actuator          |
| Spring MVC        | user, course, enrollment            | DispatcherServlet, filters, interceptors |
| Spring Data JPA   | user, course, enrollment            | Hibernate, N+1, fetch strategies         |
| Spring Security   | user (auth), others (JWT filter)    | SecurityFilterChain, JWT, RBAC           |
| Spring Cloud GW   | api-gateway                         | Routing, filters, predicates             |
| OpenFeign         | course, enrollment                  | Declarative REST client, inter-service   |
| Spring Kafka      | enrollment (producer), notification | Topics, partitions, consumer groups      |
| Spring Data Redis | course-service                      | Cache-aside, TTL, eviction               |
| MySQL             | user, course, enrollment            | Schema design, indexes, transactions     |
| Docker            | All (docker-compose)                | Containers, images, compose              |
| Maven             | Build tool                          | Multi-module, dependency management      |
| JWT               | user-service issues, gateway checks | Claims, signing, expiry                  |
| Lombok            | All                                 | Boilerplate reduction                    |

---

## JPA Relationships Covered (CRITICAL for interviews)

| Relationship Type | Where                                | Notes                                    |
|-------------------|--------------------------------------|------------------------------------------|
| @ManyToMany       | User <-> Role                        | With @JoinTable, EAGER fetch for roles   |
| @OneToOne         | User <-> UserProfile                 | Bidirectional, CascadeType.ALL           |
| @ManyToOne        | Course -> Category                   | FetchType.LAZY (default)                 |
| @ManyToOne        | Module -> Course                     | Course owns the relationship             |
| @OneToMany        | Course -> List<Module>               | Bidirectional, mappedBy                  |
| @OneToMany        | Module -> List<Lesson>               | Cascade operations                       |
| @ManyToOne        | Enrollment -> Student (User ID)      | Cross-service: stores ID, not entity     |
| @OneToMany        | Enrollment -> List<LessonProgress>   | Progress tracking                        |

---

## Database Design

### edu_users schema (User Service)
```
users: id, email(UNIQUE), password, first_name, last_name, active, created_at
roles: id, name(UNIQUE) -- values: ROLE_STUDENT, ROLE_INSTRUCTOR, ROLE_ADMIN
user_roles: user_id(FK), role_id(FK) -- ManyToMany join table
user_profiles: id, user_id(FK UNIQUE), bio, phone, profile_pic_url, updated_at
```

### edu_courses schema (Course Service)
```
categories: id, name(UNIQUE), description, created_at
courses: id, title, description, instructor_id, category_id(FK), price, status, created_at
modules: id, course_id(FK), title, description, order_index, created_at  
lessons: id, module_id(FK), title, content, type, duration_minutes, order_index, created_at
```

### edu_enrollments schema (Enrollment Service)
```
enrollments: id, student_id, course_id, enrolled_at, status, completed_at
lesson_progress: id, enrollment_id(FK), lesson_id, completed, completed_at
```

---

## Project Phases & Status

### Phase 1: Foundation + User Service [STATUS: IN_PROGRESS]
**What you learn:**
- Maven multi-module parent POM
- Spring Boot project structure (layers)
- JPA entities with relationships (@OneToOne, @ManyToMany)
- Spring Security with JWT
- PasswordEncoder, SecurityFilterChain
- Global exception handling
- DTOs vs Entities (why separate?)
- @Transactional basics
- REST API best practices

**Files created:** See Phase 1 section below.

### Phase 2: Course Service [STATUS: PENDING]
**What you learn:**
- More JPA: @ManyToOne, @OneToMany bidirectional
- Redis caching with @Cacheable, @CacheEvict
- OpenFeign for calling user-service
- N+1 problem and how to fix it (JOIN FETCH)
- Cascade operations in JPA
- Pagination with Pageable

### Phase 3: Enrollment Service [STATUS: PENDING]
**What you learn:**
- Cross-service data (storing IDs, not foreign entities)
- Kafka producer (sending events)
- Complex business logic (can't enroll twice, progress calculation)
- @Transactional propagation types
- OpenFeign error handling (Feign circuit breaker)

### Phase 4: Notification Service [STATUS: PENDING]
**What you learn:**
- Kafka consumer
- Consumer groups
- Idempotent consumers
- Event-driven architecture patterns

### Phase 5: API Gateway [STATUS: PENDING]
**What you learn:**
- Spring Cloud Gateway (reactive)
- Route configuration
- Global JWT filter
- Pre/Post filters
- CORS configuration

### Phase 6: Docker + CI/CD [STATUS: PENDING]
**What you learn:**
- Dockerfile (multi-stage build)
- docker-compose.yml for local dev
- GitHub Actions CI/CD pipeline
- Environment variable management

---

## Layer Architecture (Every Service Follows This)

```
HTTP Request
    |
[Controller Layer]      -- Only handles HTTP: reads request, calls service, returns response
    |
[Service Layer]         -- Business logic lives here. @Transactional here.
    |
[Repository Layer]      -- Data access only. JpaRepository<Entity, ID>
    |
[Entity Layer]          -- JPA entities mapped to DB tables
    |
[Database]

[DTO Layer]             -- Data Transfer Objects cross layer boundaries
                           Request DTOs come IN, Response DTOs go OUT
                           Entities NEVER exposed to clients directly

[Exception Layer]       -- Custom exceptions + @ControllerAdvice for global handling
[Config Layer]          -- Security, Redis, Feign, etc.
[Security Layer]        -- JWT filter, UserDetails, SecurityFilterChain
```

---

## Phase 1: Detailed File Breakdown

### What is a Parent POM?
Maven multi-module: one parent pom.xml manages all child services.
Benefits: consistent versions, shared config, build all at once with `mvn install`.

```
edu-portal/ (root = parent pom)
├── pom.xml                    <-- Parent POM (aggregator)
├── user-service/
│   ├── pom.xml                <-- Child POM (inherits parent)
│   └── src/main/java/com/eduportal/userservice/
│       ├── UserServiceApplication.java
│       ├── config/
│       │   ├── ApplicationConfig.java   -- PasswordEncoder, AuthenticationManager beans
│       │   └── SecurityConfig.java      -- SecurityFilterChain, permit/protect rules
│       ├── security/
│       │   ├── JwtUtil.java             -- JWT generate/validate
│       │   ├── JwtAuthenticationFilter.java  -- reads JWT from header, sets context
│       │   └── CustomUserDetailsService.java -- loads user from DB for Spring Security
│       ├── entity/
│       │   ├── User.java                -- @ManyToMany roles, @OneToOne profile
│       │   ├── Role.java                -- enum: ROLE_STUDENT, ROLE_INSTRUCTOR, ROLE_ADMIN
│       │   └── UserProfile.java         -- @OneToOne with User
│       ├── repository/
│       │   ├── UserRepository.java      -- findByEmail, existsByEmail
│       │   ├── RoleRepository.java      -- findByName
│       │   └── UserProfileRepository.java
│       ├── dto/
│       │   ├── RegisterRequest.java     -- Input DTO
│       │   ├── LoginRequest.java        -- Input DTO
│       │   ├── AuthResponse.java        -- Output: token + user info
│       │   ├── UserDto.java             -- Output: user info (no password!)
│       │   └── UpdateProfileRequest.java
│       ├── service/
│       │   ├── AuthService.java         -- register(), login() business logic
│       │   └── UserService.java         -- getUser(), updateProfile()
│       ├── controller/
│       │   ├── AuthController.java      -- POST /api/auth/register, /api/auth/login
│       │   └── UserController.java      -- GET /api/users/me, PUT /api/users/me/profile
│       ├── exception/
│       │   ├── ResourceNotFoundException.java
│       │   ├── DuplicateEmailException.java
│       │   ├── ErrorResponse.java
│       │   └── GlobalExceptionHandler.java   -- @ControllerAdvice
│       └── DataInitializer.java         -- Seeds roles on startup
│   └── src/main/resources/
│       └── application.yml
├── course-service/ (Phase 2)
├── enrollment-service/ (Phase 3)
├── notification-service/ (Phase 4)
├── api-gateway/ (Phase 5)
└── docker-compose.yml
```

---

## Key Concepts Explained

### Why DTOs and not Entities directly?
1. **Security**: Entity has `password` field. You don't want to accidentally send it in response.
2. **Decoupling**: DB schema changes don't break your API contract.
3. **Shape control**: Client might need different shape than your DB table.
4. **Bidirectional relationships**: Direct serialization causes infinite loops (User -> Role -> User -> ...).

### What is @Transactional?
- Wraps a method in a database transaction.
- If ANY exception is thrown, the ENTIRE transaction rolls back.
- Applied on service layer methods.
- Default behavior: rolls back on RuntimeException, NOT on checked Exception.
- `@Transactional(rollbackFor = Exception.class)` to rollback on checked too.

### Spring Security Flow (JWT)
```
Request comes in
    → JwtAuthenticationFilter (reads "Authorization: Bearer <token>" header)
    → Validates JWT signature and expiry
    → Extracts user email from token
    → Calls CustomUserDetailsService.loadUserByUsername(email)
    → Creates UsernamePasswordAuthenticationToken
    → Sets it in SecurityContextHolder
    → Request proceeds to Controller
    → Controller can access current user via SecurityContextHolder.getContext().getAuthentication()
```

### N+1 Problem (your resume mentions fixing it)
```
// N+1 Problem: 1 query for courses, then N queries for each course's modules
List<Course> courses = courseRepository.findAll(); // Query 1
for (Course c : courses) {
    c.getModules().size(); // Query for each course! (N queries)
}

// Fix: JOIN FETCH in JPQL
@Query("SELECT c FROM Course c JOIN FETCH c.modules WHERE c.status = :status")
List<Course> findAllWithModules(@Param("status") CourseStatus status);

// Or use @EntityGraph
@EntityGraph(attributePaths = {"modules"})
List<Course> findByStatus(CourseStatus status);
```

---

## Running the Project (Quick Reference)

### Prerequisites
- Java 17, Maven, Docker Desktop

### Start Infrastructure
```bash
docker-compose up -d  # starts MySQL, Redis, Kafka, Zookeeper
```

### Build All
```bash
# From project root (D:/MyJavaExpProject)
/path/to/mvn clean install -DskipTests
```

### Run Services (each in separate terminal)
```bash
# User Service
cd user-service && mvn spring-boot:run

# Course Service  
cd course-service && mvn spring-boot:run

# Enrollment Service
cd enrollment-service && mvn spring-boot:run

# Notification Service
cd notification-service && mvn spring-boot:run

# API Gateway (last, after all services up)
cd api-gateway && mvn spring-boot:run
```

### Test with Postman
1. POST http://localhost:8080/api/auth/register
2. POST http://localhost:8080/api/auth/login → copy token
3. All other requests: Header `Authorization: Bearer <token>`

---

## Interview Talking Points (Phase 1)

**Q: Tell me about the architecture of your project?**
A: "We built a microservices-based education platform with 5 services: user-service handles authentication and user management, course-service manages the course catalog with categories/modules/lessons, enrollment-service tracks student enrollments and progress, notification-service handles async events via Kafka, and an API gateway handles routing and JWT validation. Each service has its own database (Database per Service pattern), which ensures loose coupling and independent deployability."

**Q: How did you implement JWT authentication?**
A: "The user-service issues JWTs on login. The JWT contains the user's email, ID, and roles as claims. We use HS512 signing algorithm. The API gateway has a global JWT filter - every incoming request gets the token extracted from the Authorization header, validated (signature + expiry), and the user identity is passed to downstream services via HTTP headers. Individual services trust these headers since requests can only come through the gateway in production."

**Q: How do your microservices communicate?**
A: "Synchronous communication via REST using Spring Cloud OpenFeign - a declarative REST client where you define an interface with @FeignClient and Spring generates the implementation. Asynchronous communication via Apache Kafka - for example, when a student enrolls, the enrollment-service publishes an EnrollmentCreated event to a Kafka topic, and the notification-service consumes it. This decouples the services - enrollment-service doesn't need to know who's listening."

**Q: Explain @OneToMany and @ManyToMany with examples from your project.**
A: "In our Course entity, a course has many modules (@OneToMany), and each module belongs to one course (@ManyToOne) - this is a bidirectional relationship. The 'many' side (Module) holds the foreign key column (course_id). The 'one' side (Course) uses mappedBy='course' to tell JPA the Module entity owns this relationship. For ManyToMany - a User can have multiple Roles, and a Role can belong to multiple Users. We use @JoinTable to define the join table (user_roles) with user_id and role_id columns."
