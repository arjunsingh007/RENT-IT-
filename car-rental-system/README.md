# DriveEase — Full-Stack Car Rental Management System

A full-stack **Car Rental Management System** built with **Core Java 17 (OOP Architecture + Embedded HTTP Server)**, **MySQL**, and **HTML5/CSS3/Vanilla JavaScript**.

## Key Features & Architecture
- **Object-Oriented Design:**
  - **Abstraction & Encapsulation:** Abstract `Vehicle` base class with private fields and encapsulated state transitions.
  - **Inheritance & Polymorphism:** `Hatchback`, `Sedan`, `SUV`, and `Luxury` subclasses override `calculateRentalCost(int days)` with distinct pricing rules (multi-day discounts, insurance surcharges, and luxury taxes).
  - **Factory Design Pattern:** `VehicleFactory` dynamically instantiates the appropriate subclass from database records.
- **Layered Backend (DAO + Service + HTTP Handler):**
  - Clean separation between `model`, `dao` (JDBC + `PreparedStatement`), `service` (ACID transaction management with commit/rollback), and `server` (RESTful JSON API + classpath static asset server).
- **Interactive Frontend:**
  - Live fleet filtering by category and availability, real-time dynamic quote calculation, interactive booking modal/form, fleet return workflow, and summary dashboard metrics.
- **Zero-Config Railway Deployment:**
  - Reads Railway's `PORT` and `MYSQL*` environment variables out of the box, bundles frontend assets inside the runnable fat JAR (`maven-shade-plugin`), and auto-initializes database tables on startup.

## Local Setup
1. Create a MySQL database named `car_rental` (or run `database/schema.sql`).
2. Build the project:
   ```bash
   mvn clean package
   ```
3. Run the application:
   ```bash
   java -jar target/car-rental-app.jar
   ```
4. Open `http://localhost:8080` in your browser.

## Deploying on Railway
1. Push all files in this folder directly to the root of a GitHub repository.
2. On Railway, click **New Project -> Deploy from GitHub repo**.
3. Click **+ New -> Database -> Add MySQL**.
4. In your Java service **Variables** tab, reference `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD` from the MySQL service.
5. Under **Settings -> Networking**, click **Generate Domain**.
