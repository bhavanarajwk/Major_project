# WEBTRAK Microservices - Implementation Summary

## Completed Services (4 of 8)

### 1. auth-service (port 8081)
- **Structure**: controller → service → serviceImpl → repository → entity → dto → config → exception → util → security
- **Features**: Login (email/password), JWT generation, register credentials (Admin), validate token
- **Entities**: AuthUser, GlobalRole, UserStatus
- **Config**: JwtProperties, JwtUtil, SecurityConfig, OpenApiConfig, JwtAuthenticationFilter
- **DB**: webtrak_auth

### 2. user-service (port 8082)
- **Structure**: Same layered architecture
- **Features**: Create user (Admin + X-Admin-Password), get by email/employeeId/id, update profile (self), update user (HR), list users with filters (HR)
- **Entities**: User, UserType, UserStatus, GlobalRole
- **Config**: JWT validation (shared secret), SecurityConfig, OpenApiConfig
- **DB**: webtrak_users

### 3. project-service (port 8083)
- **Structure**: Same layered architecture
- **Features**: Create project (single/bulk), get by code/id, update, list all (HR), list by manager/employee
- **Entities**: Project, ProjectType
- **Config**: JWT, SecurityConfig, OpenApiConfig
- **DB**: webtrak_projects

### 4. allocation-service (port 8084)
- **Structure**: Same layered architecture
- **Features**: Create allocation (HR), get by id, list all with filters (HR), list by user/project, list expiring, cron to deactivate expired
- **Entities**: Allocation, AllocationType (FULL_TIME, PART_TIME, STAFFING, LOCKED, BENCH)
- **Config**: JWT, SecurityConfig, OpenApiConfig, @EnableScheduling
- **DB**: webtrak_allocations
- **Cron**: @Scheduled(cron = "0 0 0 * * ?") deactivateExpired()

---

### 5. leave-service (port 8085) ✅
- **Structure**: Same layered architecture
- **Entities**: LeaveRequest, LeaveType (LEAVE, WFH, COMP_OFF), LeaveStatus, LeaveManagerApproval, LeaveBalance, LeaveTransaction
- **Features**: Apply leave, update pending leave, manager approve (per project), HR final approve/reject, get balance, list all (HR), award leave (Admin)
- **Cron**: `@Scheduled(cron = "0 0 0 1 * ?")` monthly leave addition (1.5 days primary Jan–Jul / secondary Aug–Dec); `@Scheduled(cron = "0 0 12 * * ?")` auto-approve manager pending at 12 PM on leave start date
- **Rules**: Comments max 200 chars, borrow up to -3 days, weekends excluded (LeaveDateUtil), half-day single day only, overlap prevention
- **DB**: webtrak_leave

---

## Remaining Services (3 of 8)

Clone the structure from **leave-service** or **allocation-service** and adapt:

### 6. time-log-service (port 8086) ✅
- **Structure**: Same layered architecture
- **Entities**: TimeLog, TimeLogStatus (SUBMITTED, APPROVED, REJECTED)
- **Features**: Create time log (0–3 hours), update/delete own if SUBMITTED, list my logs, list all (HR/Manager), approve single/batch (Manager), total hours per day, export
- **Rules**: Hours 0–3 per entry, edit/delete only when SUBMITTED
- **DB**: webtrak_timelog

### 7. request-service (port 8087) ✅
- **Structure**: Same layered architecture
- **Entities**: UserRequest, RequestType (LEAVE, WFH, COMP_OFF), RequestStatus, RequestManagerApproval
- **Features**: Create request (comments required, COMP_OFF requires compOffDetails), update/delete own pending, HR delete any pending, manager approve per project, HR final approve/reject, list my requests, list all (HR/Manager) with filters
- **Rules**: Overlap prevention, rejection message required, comments max 200 chars
- **DB**: webtrak_request

### 8. notification-service (port 8088) ✅
- **Structure**: consumer, config, controller, dto, exception, service, util, entity (NotificationLog), repository
- **Features**: Kafka consumer for 4 topics, send email via SMTP (@Async), Kafka producer, retry (FixedBackOff 3), POST /api/v1/notifications/publish
- **Topics**: leave-request-created, leave-approved-rejected, leave-reminder, time-log-default
- **Config**: KafkaTopicConfig, KafkaConsumerConfig, KafkaProducerConfig, NotificationProperties, AsyncConfig
- **DB**: webtrak_notification

---

## Common Pattern for Each Service

1. **pom.xml**: Spring Boot 3.2.5, Java 17, spring-boot-starter-data-jpa, -security, -validation, -web, postgresql, jjwt (0.12.5), springdoc-openapi-starter-webmvc-ui (2.3.0), lombok
2. **application.yml**: spring.datasource.url (jdbc:postgresql://localhost:5432/webtrak_<name>), server.port, jwt.secret, springdoc paths
3. **Package**: com.webknot.webtrak.<servicename>
4. **Layers**: controller, service, service.impl, repository, entity, dto, mapper, exception, config, util, security (JwtAuthenticationFilter)
5. **Exception**: ResourceNotFoundException, BadRequestException, ErrorResponse, GlobalExceptionHandler
6. **Util**: ApiResponse<T>
7. **Config**: JwtProperties, JwtUtil, SecurityConfig (JWT filter + permit swagger), OpenApiConfig
8. **Security**: JwtAuthenticationFilter (extract Bearer, parse token, set SecurityContext)
9. **Controllers**: @PreAuthorize("hasRole('ADMIN')"), etc., ApiResponse wrapper, Pageable for list APIs

---

## Running

1. Create PostgreSQL databases: webtrak_auth, webtrak_users, webtrak_projects, webtrak_allocations (and webtrak_leave, webtrak_timelog, webtrak_request, webtrak_notification when built).
2. Set same **JWT_SECRET** for all services (e.g. in IDE run config or env).
3. Run each service: `cd auth-service && mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run` (Unix).
4. Swagger: http://localhost:8081/swagger-ui.html (auth), 8082 (user), 8083 (project), 8084 (allocation).

---

## Postman

- **postman/auth-login.json**: POST /api/v1/auth/login with email/password
- **postman/user-create.json**: POST /api/v1/users with Authorization Bearer + X-Admin-Password
- **postman/project-create.json**: POST /api/v1/projects with Authorization Bearer

Use login response `accessToken` as {{accessToken}} in other requests.
