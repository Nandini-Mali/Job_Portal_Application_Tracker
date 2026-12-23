# Job Portal and Application Tracker

A Java-based desktop application developed using Java Swing that connects job seekers and recruiters on a single platform.

## Features

### Job Seeker
- View and search available jobs.
- Apply for job opportunities.
- Track application status.
- View submitted applications.

### Recruiter
- Post new job openings.
- View job applicants.
- Update application status.
- Close job postings.

## Technologies Used

- Java 17
- Java Swing
- JDBC
- H2 Database
- Maven
- JUnit 5
- Eclipse IDE

## Project Architecture

The project follows a layered architecture:

```text
UI Layer
   ↓
Service Layer
   ↓
Repository Layer
   ↓
H2 Database
```

## Database

The application uses an embedded H2 database with two main tables:

- Jobs
- Applications

## Testing

JUnit 5 is used for service-layer testing.

- JobServiceTest
- ApplicationServiceTest

Run tests using:

```bash
mvn test
```

## How to Run

1. Clone the repository.
2. Import the project into Eclipse as an Existing Maven Project.
3. Update Maven dependencies.
4. Open `Main.java`.
5. Run as Java Application.

## Future Enhancements

- User authentication.
- Resume file upload.
- Email notifications.
- Advanced job search.

## Author

**Nandini Mali**

Developed as part of practical software development work with **Nexora Technologie**.