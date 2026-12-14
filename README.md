# Resident and Staff Management System

A web-based management application built using Java, Spring Boot, Spring Security, Thymeleaf, and MySQL. It enables administrators to efficiently manage resident and staff records through a secure dashboard.

## Features

- Admin authentication and secure login
- Resident Management (Add, View, Update, Delete, Search)
- Staff Management (Add, View, Update, Delete, Search)
- Dashboard with total resident and staff counts
- Department-wise staff analytics
- Recent residents overview
- Pagination for resident and staff records
- Form validation and duplicate email validation
- Admin Profile Management
- Secure password encryption using BCrypt
- JPA Auditing (Created At and Updated At)
- Export Resident records to Excel (.xlsx)
- Export Staff records to Excel (.xlsx)
- Protected routes and logout functionality

## Technologies Used

- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Hibernate
- Thymeleaf
- MySQL
- Maven
- HTML and CSS
- JUnit and Mockito

## Prerequisites

- JDK compatible with the project's Maven configuration
- IntelliJ IDEA or another Java IDE
- MySQL Server
- Maven

## Setup and Installation

1. Clone or download this repository.
2. Open the project in IntelliJ IDEA.
3. Create a MySQL database named `resident_staff_db`.
4. Configure your database credentials in `src/main/resources/application.properties`.
5. Make sure your MySQL server is running.
6. Run the main Spring Boot application class: `DemoApplication.java`.
7. Open `http://localhost:8080/login` in your browser.
8. Sign in using the administrator account configured for your application.

**Security Note:** Never upload actual database passwords or administrator credentials to GitHub. Keep `application.properties` excluded from version control and use the example configuration where required.

## Excel Export

The application supports exporting records into Excel `.xlsx` files.

- Resident records: `/export/residents`
- Staff records: `/export/staff`

The exported Excel files can be opened using Microsoft Excel or other compatible spreadsheet applications.

## Project Structure

```text
src/
 ├── main/
 │   ├── java/com/example/demo/
 │   │   ├── config/
 │   │   ├── controller/
 │   │   ├── entity/
 │   │   ├── repository/
 │   │   └── service/
 │   └── resources/
 │       ├── templates/
 │       └── application-example.properties
 └── test/
     └── java/com/example/demo/

pom.xml
README.md
```

## Future Improvements

- Cloud deployment
- Enhanced dashboard analytics
- Advanced reporting features
- Improved role-based access control

## Author

Developed as a Java and Spring Boot project to demonstrate backend development, database management, authentication, and full CRUD operations.