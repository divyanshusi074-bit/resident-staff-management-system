# Resident and Staff Management System

A secure, web-based **Resident and Staff Management System** developed using Java and Spring Boot. The application provides an admin dashboard to manage resident and staff information, monitor records, and export data to Excel.

Built to demonstrate practical backend development concepts, layered architecture, database integration, authentication, and CRUD operations.

## Key Features

### Admin & Security
- Secure admin login using Spring Security
- Password encryption using BCrypt
- Protected application routes
- Admin profile management
- Secure logout functionality

### Resident Management
- Add, view, update, and delete resident records
- Search residents
- Pagination for resident records
- Form validation
- Duplicate email validation

### Staff Management
- Add, view, update, and delete staff records
- Search staff
- Pagination for staff records
- Department and role management
- Form validation and duplicate email validation

### Dashboard & Reporting
- Total resident and staff counts
- Department-wise staff analytics
- Recent residents overview
- Excel export for resident records
- Excel export for staff records

### Additional Features
- JPA Auditing for Created At and Updated At timestamps
- Centralized exception handling
- Unit testing using JUnit and Mockito

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Spring Boot | Backend application framework |
| Spring MVC | Web request handling |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Thymeleaf | Server-side template engine |
| HTML & CSS | Frontend |
| Maven | Dependency and build management |
| Apache POI | Excel file generation |
| JUnit & Mockito | Testing |

## Application Screenshots

_Add actual application screenshots here._

Suggested screenshots:
- Admin Login
- Management Dashboard
- Resident Management
- Staff Management
- Admin Profile
- Excel Export

## Project Architecture

The application follows a layered architecture:

- **Controller Layer:** Handles incoming HTTP requests and responses.
- **Service Layer:** Contains application business logic.
- **Repository Layer:** Handles database interactions using Spring Data JPA.
- **Entity Layer:** Defines application data models.
- **Configuration Layer:** Contains application and security configuration.

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   │
│   └── resources/
│       ├── templates/
│       └── application-example.properties
│
└── test/
    └── java/com/example/demo/

pom.xml
README.md
```

## Prerequisites

- JDK compatible with the project's Maven configuration
- IntelliJ IDEA or another Java IDE
- MySQL Server
- Maven

## Setup and Installation

**1. Clone the repository**

```bash
git clone https://github.com/divyanshusi074-bit/resident-staff-management-system.git
```

**2. Open the project**

Open the cloned project in IntelliJ IDEA.

**3. Create the database**

Create a MySQL database:

```sql
CREATE DATABASE resident_staff_db;
```

**4. Configure database connection**

Configure your local database credentials in:

```text
src/main/resources/application.properties
```

Use the example configuration as a reference where required. Do not commit actual passwords or credentials.

**5. Run the application**

Run the main application class:

```text
DemoApplication.java
```

**6. Open the application**

Visit:

```text
http://localhost:8080/login
```

Sign in using the administrator account configured for the application.

## Excel Export

The application provides Excel `.xlsx` export functionality.

| Module | Endpoint |
|---|---|
| Residents | `/export/residents` |
| Staff | `/export/staff` |

Exported files can be opened using Microsoft Excel or compatible spreadsheet applications.

## Testing

The project includes unit testing using:

- JUnit
- Mockito

Tests help verify service-layer functionality and application behavior.

## Future Improvements

- Cloud deployment
- Enhanced dashboard analytics
- Advanced reporting features
- Improved role-based access control

## Author

Developed as a Java and Spring Boot project to demonstrate backend development, database management, authentication, application architecture, and full CRUD functionality.

**GitHub Repository:**  
https://github.com/divyanshusi074-bit/resident-staff-management-system