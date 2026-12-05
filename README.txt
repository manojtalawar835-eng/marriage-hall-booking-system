MARRIAGE HALL BOOKING MANAGEMENT SYSTEM - RUN IN ECLIPSE

REQUIREMENTS
1. JDK 17 or later
2. Eclipse IDE for Enterprise Java and Web Developers (or Eclipse with Spring Tools)
3. MySQL Server 8.x
4. Internet connection for Maven dependencies and Bootstrap CDN

IMPORT INTO ECLIPSE
1. Extract MarriageHallBookingManagement.zip.
2. Open Eclipse -> File -> Import -> Maven -> Existing Maven Projects.
3. Browse to the extracted MarriageHallBookingManagement folder.
4. Select pom.xml and click Finish. Wait for Maven dependencies to download.
5. Open src/main/resources/application.properties.
6. Change spring.datasource.password=YOUR_MYSQL_PASSWORD to your actual MySQL root password.
   If your MySQL username is not root, change spring.datasource.username too.
7. Start MySQL Server.
8. Right-click MarriageHallBookingApplication.java -> Run As -> Java Application
   (or Run As -> Spring Boot App if Spring Tools is installed).
9. Open http://localhost:8080 in your browser.

PAGES
Page 1: http://localhost:8080/ (home page with VIVAHA logo and wedding hall illustration)
Page 2: http://localhost:8080/booking.html (booking management dashboard)

FEATURES
- Add, view, edit, cancel and permanently delete bookings.
- Confirmation popup appears before cancel and delete.
- Cancel changes status to CANCELLED and keeps the record.
- Delete permanently removes the record after confirmation.
- Five sample halls with fixed rent and capacity. Selecting a hall automatically fills both.
- All halls have capacity above 50.
- Event date must be in the future.
- Same hall cannot be booked twice for the same date unless the earlier booking is CANCELLED.
- Reports by date range, minimum capacity and status.
- REST API under /api/v1/hall-bookings.

SAMPLE HALLS AND PRICES
Royal Palace Convention Hall - capacity 500 - Rs. 85,000
Grand Lotus Wedding Hall - capacity 350 - Rs. 65,000
Maharaja Banquet Hall - capacity 250 - Rs. 50,000
Green Garden Function Hall - capacity 180 - Rs. 35,000
Sree Lakshmi Kalyana Mantapa - capacity 120 - Rs. 25,000

DATABASE
The app connects to MySQL database marriage_hall_db. The JDBC URL creates the database if it does not exist.
Hibernate creates/updates the MarriageHallBookings table on startup (ddl-auto=update).
A matching manual schema is included at src/main/resources/schema.sql.

IMPORTANT
- The rent and capacity are assigned by the backend based on the selected hall. They are not free-text fields.
- The sample hall names and prices are demo values. Edit the hallCatalog map in MarriageHallServiceImpl.java to change them.
- This is a local mini-project demo; it does not include authentication or real payment processing.
