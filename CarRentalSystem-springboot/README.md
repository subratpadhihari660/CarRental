# Car Rental Management System (Spring Boot)

This is a full rewrite of the original raw-JSP **CarRentalSystem** project as a proper
**Spring Boot 3 + Maven** application, with real, role-based **admin access** instead of a
hardcoded email check.

## What changed from the original JSP project

| Original | This project |
|---|---|
| Raw `.jsp` files with `<% %>` scriptlets and inline JDBC | Spring MVC controllers + Spring Data JPA repositories |
| Hardcoded DB credentials (`root`/`root`) in every JSP | Externalized via `application.properties` / env vars |
| Plaintext passwords stored in the `login` table | BCrypt-hashed passwords via Spring Security |
| `"admin@gmail.com".equals(email)` scattered around | A real `ROLE_ADMIN` enforced centrally in `SecurityConfig`, with a dedicated `/admin/**` panel |
| No CSRF protection | CSRF protection enabled on all forms (Thymeleaf + Spring Security dialect) |
| SQL injection-safe (it already used `PreparedStatement`) | Still parameterized, now via JPA |

## Requirements

- JDK 17+
- Maven 3.8+ (or use the included `mvnw` wrapper if you add one)
- MySQL 8 (or nothing — an H2 in-memory DB is on the classpath as a fallback for local testing)

## Running locally against MySQL

1. Create the database (or let it auto-create — see `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE car_rental;
   ```
2. Set environment variables if your MySQL isn't `root`/`root` on `localhost:3306`:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/car_rental?useSSL=false&serverTimezone=UTC"
   export DB_USERNAME=root
   export DB_PASSWORD=your_password
   ```
3. Run it:
   ```bash
   mvn spring-boot:run
   ```
4. The app is at `http://localhost:8080`.

`spring.jpa.hibernate.ddl-auto=update` means Hibernate creates/updates the `users` and
`booking` tables automatically on startup — you don't need to run `car_rental.sql` manually.

## Default admin account

On first startup, `DataInitializer` seeds one admin account if it doesn't already exist:

- **Email:** `admin@gmail.com` (override with `ADMIN_EMAIL`)
- **Password:** `admin123` (override with `ADMIN_PASSWORD`)

**Change this password (or the env vars) before deploying anywhere public.**

Log in with these credentials at `/login`, then visit `/admin/dashboard` for the admin panel:
- `/admin/dashboard` — booking/user stats
- `/admin/bookings` — view, edit, cancel, or delete **any** user's booking
- `/admin/users` — view and delete user accounts (blocked from deleting the last remaining admin)

Regular users who sign up via `/signup` always get `ROLE_USER` — there's no way to
self-register as admin, unlike the original app where "admin" was just whichever email
happened to match a string comparison.

## Project layout

```
src/main/java/com/carrental/
  CarRentalApplication.java      - main entrypoint
  config/
    SecurityConfig.java          - role-based access rules, form login
    DataInitializer.java         - seeds the default admin account
  entity/                        - User, Booking (JPA entities)
  repository/                    - Spring Data JPA repositories
  service/                       - UserService, BookingService (business logic)
  security/                      - CustomUserDetails(Service) for Spring Security
  controller/
    HomeController.java          - public pages (/, /fleet, /about, ...)
    AuthController.java          - /login, /signup
    BookingController.java       - /book, /account, /booking/edit, /booking/update, /booking/cancel
    AdminController.java         - /admin/** (dashboard, bookings, users)
  model/Car.java                 - static fleet catalog for the Book Now page

src/main/resources/
  application.properties
  templates/                     - Thymeleaf views (ported 1:1 from the original JSP pages)
  static/assets, static/vendor   - original CSS/JS/Bootstrap/jQuery/images, unchanged
```

## Note on building in this sandbox

This project was written and reviewed here, but could not be compiled in this sandbox
because Maven Central isn't reachable from the tool environment's network allowlist. It
uses ordinary, current Spring Boot 3.3.4 starter dependencies, so `mvn spring-boot:run` /
`mvn package` should work normally on your own machine or CI once dependencies are pulled
from Maven Central as usual. If you hit any compile error when you build it, send it back
and it can be fixed directly.
