# MARRIAGE HALL BOOKING MANAGEMENT SYSTEM

## Project Screenshots

### 1. Home Page
![Home Page](home.png)

### 2. Booking Dashboard
![Booking Dashboard](dashboard%20.png)

### 3. Booking Report
![Booking Report](booking%20by%20report.png)
---

## Requirements
1. JDK 17 or later
2. Eclipse IDE for Enterprise Java and Web Developers
3. MySQL Server 8.x
4. Internet connection for Maven dependencies and Bootstrap CDN

## Features
- Add, view, edit, cancel and permanently delete bookings.
- Five predefined marriage halls.
- Automatic rent and capacity selection.
- Future event date validation.
- Duplicate booking prevention.
- Booking reports by date range, capacity and status.
- REST API under `/api/v1/hall-bookings`.

## Technologies Used
- Java 17
- Spring Boot
- Spring Data JPA
- MySQL / TiDB Cloud
- HTML, CSS, JavaScript
- Bootstrap
- Maven

## Local Setup
1. Import the project into Eclipse as an Existing Maven Project.
2. Configure MySQL credentials in `application.properties`.
3. Start MySQL Server.
4. Run `MarriageHallBookingApplication.java`.
5. Open http://localhost:8080.
