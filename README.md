# Online Ticket Booking System

A full-stack Java web application for booking Bus, Train, and Movie tickets.

## Tech Stack

| Layer    | Technology                    |
|----------|--------------------------------|
| Frontend | JSP + HTML5 + CSS3 + AJAX      |
| Backend  | Java Servlets (Jakarta EE 10)  |
| Pattern  | Custom MVC with DAO layer      |
| Database | MySQL 8+                       |
| Build    | Maven 3.8+                     |
| Server   | Apache Tomcat 10+              |

## Project Structure

```
TicketBookingSystem/
├── pom.xml
├── sql/
│   └── schema.sql                      (Run this first)
└── src/main/
    ├── java/com/ticketbooking/
    │   ├── controller/
    │   │   ├── FrontController.java    (Single entry-point servlet)
    │   │   ├── UserController.java
    │   │   ├── SearchController.java
    │   │   └── BookingController.java
    │   ├── dao/
    │   │   ├── UserDAO.java
    │   │   ├── ScheduleDAO.java
    │   │   ├── SeatDAO.java
    │   │   └── BookingDAO.java
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Route.java
    │   │   ├── Schedule.java
    │   │   ├── Seat.java
    │   │   ├── Booking.java
    │   │   └── Payment.java
    │   └── util/
    │       ├── DBConnection.java       (JDBC connection helper)
    │       └── PasswordUtil.java       (SHA-256 hashing + booking ref generator)
    └── webapp/
        ├── index.jsp                   (Home / hero search page)
        ├── css/style.css
        ├── WEB-INF/web.xml
        └── jsp/
            ├── user/
            │   ├── login.jsp
            │   ├── register.jsp
            │   └── profile.jsp
            ├── booking/
            │   ├── search.jsp          (Search results listing)
            │   ├── seat_selection.jsp  (Interactive seat map)
            │   ├── payment.jsp         (Payment simulation form)
            │   ├── confirmation.jsp    (Booking confirmed screen)
            │   ├── history.jsp         (User booking history)
            │   └── detail.jsp          (Full ticket detail view)
            └── error.jsp
```

## Setup Instructions

### 1. Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+
- Apache Tomcat 10.1+

### 2. Database Setup

```bash
mysql -u root -p < sql/schema.sql
```

This creates the `ticket_booking_db` database, all tables, and seeds demo data including routes, schedules, and seats.

### 3. Configure Database Connection via .env

Edit `.env`:

```
private static final String DB_URL      = "jdbc:mysql://localhost:3306/ticket_booking_db?useSSL=false&serverTimezone=UTC";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "your_password_here";  // change this
```

### 4. Build

```bash
mvn clean package
```

This produces `target/ticket-booking.war`.

### 5. Deploy

Copy the WAR file to Tomcat's `webapps/` folder:

```bash
cp target/ticket-booking.war /opt/tomcat/webapps/
```

Or deploy via your IDE (IntelliJ / Eclipse) using the built-in Tomcat integration.

### 6. Access the Application

```
http://localhost:8080/ticket-booking/
```

## Feature Walkthrough

| Feature              | How to Access                                  |
|----------------------|--------------------------------------------------|
| Register             | Click "Register" and fill in the form           |
| Login                | Click "Login" and enter credentials             |
| Search Bus/Train     | Home page, select type, enter route and date    |
| Search Movie         | Home page, click "Movie" tab, search            |
| Seat Selection       | Click "Select Seat" on any search result        |
| Payment Simulation   | After selecting seat, choose payment method     |
| Booking Confirmation | Shown after successful payment                  |
| Booking History      | "My Bookings" in the navigation bar             |
| Cancel Ticket        | History page, click "Cancel" on any booking     |
| Ticket Detail        | History page, click "Details"                   |

## MVC Architecture

```
Browser --> FrontController (Servlet)
                    |
          ----------+----------
          |         |         |
   UserController  SearchController  BookingController
          |         |         |
          ----------+----------
                    |
               DAO Layer
   (UserDAO / ScheduleDAO / SeatDAO / BookingDAO)
                    |
               MySQL Database
```

All HTTP requests hit `/app?action=<name>`. The FrontController dispatches to the correct sub-controller, which calls DAOs, sets request attributes, and forwards to a JSP view.

## Security Notes

- Passwords are stored as Bycrypt(salt + password) with a random 16-byte salt
- Session-based authentication; protected routes redirect to login
- Seat booking uses SELECT FOR UPDATE to prevent race conditions and double booking
- All database operations use PreparedStatement to prevent SQL injection

## Database Schema (Quick Reference)

```
users       -> user_id, username, email, password_hash, full_name, phone
routes      -> route_id, route_type (BUS/TRAIN/MOVIE), source, destination, operator
schedules   -> schedule_id, route_id, departure_time, arrival_time, price, available_seats
seats       -> seat_id, schedule_id, seat_number, seat_type, is_booked
bookings    -> booking_id, user_id, schedule_id, seat_id, total_amount, status, booking_ref
payments    -> payment_id, booking_id, amount, payment_method, transaction_id, status
```
