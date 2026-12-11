<<<<<<< HEAD
# Community Hall Booking System
**Student:** PARTHIB MANDAL  
**University Roll No.:** 12130824040

A simple OOP mini-project using Java Swing (desktop frontend), Spring Boot (REST backend), and MySQL (database).

## Features
- Create, view, update and delete halls
- Book a hall for a date and time range
- Prevent overlapping bookings for the same hall
- View bookings and cancel bookings
- Input validation and user-friendly error messages

## Project structure
```text
CommunityHallBookingSystem/
├── backend/       Spring Boot REST API
├── frontend/      Java Swing desktop application
├── database/      MySQL setup script
└── README.md
```

## Requirements
- JDK 17 or newer
- Apache Maven 3.8+
- MySQL Server 8+
- An IDE such as IntelliJ IDEA, Eclipse or VS Code (optional)

## 1. Set up MySQL
1. Install and start MySQL Server.
2. Open MySQL Workbench or a terminal.
3. Run `database/community_hall_db.sql`.
4. The script creates database `community_hall_db` and sample halls.

The default Spring configuration uses:
- Database: `community_hall_db`
- Username: `root`
- Password: `root`

If your MySQL password differs, edit `backend/src/main/resources/application.properties` or set environment variables:
- `DB_USERNAME`
- `DB_PASSWORD`

## 2. Run the backend
Open a terminal in the `backend` folder:

```bash
mvn clean spring-boot:run
```

The API starts at `http://localhost:8080`.
Test it by opening `http://localhost:8080/api/halls` in a browser.

## 3. Run the Swing frontend
Keep the backend running. Open another terminal in the `frontend` folder:

```bash
mvn clean compile
mvn exec:java
```

The desktop application connects to `http://localhost:8080`.

## 4. Build runnable JAR files
Backend:
```bash
cd backend
mvn clean package
java -jar target/community-hall-backend-1.0.0.jar
```

Frontend:
```bash
cd frontend
mvn clean package
mvn exec:java
```

## API endpoints
| Method | URL | Purpose |
|---|---|---|
| GET | `/api/halls` | List halls |
| POST | `/api/halls` | Add hall |
| PUT | `/api/halls/{id}` | Update hall |
| DELETE | `/api/halls/{id}` | Delete hall |
| GET | `/api/bookings` | List bookings |
| POST | `/api/bookings` | Create booking |
| PATCH | `/api/bookings/{id}/cancel` | Cancel booking |

## OOP concepts demonstrated
- **Class and object:** `Hall`, `Booking`, services and Swing screens
- **Encapsulation:** private fields with getters/setters
- **Inheritance:** `Hall` and `Booking` extend `BaseEntity`
- **Abstraction:** `BookingService` interface and abstract `BaseEntity`
- **Polymorphism:** service interface implementation and overridden entity methods
- **Overloading:** overloaded `Booking` constructor
- **Overriding:** `toString()` overrides
- **Collections:** Java `List` and repository result collections
- **Exception handling:** custom `BookingException`, REST exception handler, Swing error dialogs
- **Packages/access modifiers:** layered package structure and private/protected members
- **Database connectivity:** Spring Data JPA / Hibernate with MySQL
- **GUI:** Java Swing

## Notes
- This is an educational mini-project, not a production booking platform.
- The application has no login/payment module; it focuses on hall and booking operations.
- Do not commit real database passwords to a public repository. Change the sample password before deployment.
=======
# community-hall-booking-system
A web-based platform for browsing, reserving, and managing community hall bookings online
>>>>>>> bd3a742fe492b3f78a46cc27e3924b90cc81018f
