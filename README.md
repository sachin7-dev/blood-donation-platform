# Blood Donation Network & Emergency Matching Platform

## Overview

A full-stack Java and modern web application that connects volunteer blood donors, patients, and hospitals during emergencies. It combines clinical ABO/Rh compatibility matching, a 56-day donor safety rest period, cold-storage blood stock tracking, donor follow-up workflows, and an accessible, everyday-friendly user interface.

## Technologies

* **Backend:** Java 21, Spring Boot 4.0.7 (Spring Web MVC, Spring Data JPA)
* **Database:** MySQL (runtime) & H2 in-memory (`MODE=MySQL` for standalone tests)
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (zero external runtime dependencies)
* **Build & Container:** Maven Wrapper (`./mvnw`), Docker (`eclipse-temurin:21-jdk`)

## Key Features

### Clinical Matching & Donor Safety
* **ABO/Rh Compatibility Engine:** Matches recipients to all red-blood-cell-compatible donor types (from `O-` universal donors to `AB+` universal recipients).
* **City-First Priority:** Prioritizes compatible donors in the patient's city first, then exact blood-type matches, then remaining cities alphabetically.
* **56-Day Donation Rest Period:** Tracks `lastDonationDate` and automatically withholds donors inside the 56-day recovery window from urgent match results.

### Donor Directory & Management
* Register donors with availability status and optional last donation date, edit profiles (`PUT`), toggle availability (`PATCH`), record completed donations (`POST`), or remove records (`DELETE`).
* Filter by name, city, blood type quick-filter pills, availability, or 56-day readiness.
* Switch between **Cards** and **Table** views and export filtered lists to formula-safe CSV.

### Emergency Blood Requests & Unit Fulfillment
* Log patient blood type, urgency (`HIGH`, `MEDIUM`, `LOW`), units needed, hospital, city, contact phone, and ward notes.
* Track unit-by-unit collection progress (`+1 Unit Received` or `Use Blood Stock`) with automatic `FULFILLED` transition when target units are reached.
* Includes status pill tabs, search, CSV export, and print-friendly layout (`Print List`).

### Blood Bank Stock & Donor Follow-Ups
* Monitor stored blood units across all 8 blood types with `-1` / `+1` adjustments, configurable low-stock warning limits, and low-stock alerts.
* Assign compatible donors to open requests and track follow-ups (`CONTACTED` → `CONFIRMED` → `COMPLETED` / `DECLINED`); completing a donation automatically increments request units and starts the donor's 56-day rest period.

### Live Overview & Accessible UX
* Live KPI cards, SVG request fulfillment gauge, per-blood-type supply bars, urgent-need alert banner, and optional 30-second auto-refresh.
* Plain-language labels, skip-to-content link, keyboard focus outlines, 44px touch targets, **Dark/Light** display toggle, **Large Text (`A+`)** mode, Quick Search (`Ctrl+K` / `Cmd+K`), an interactive **Simple Blood Type Helper**, and an **FAQ** guide.

## Project Structure

```text
blood-donation-platform/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/blooddonation/backend/
│       │   ├── config/        # CorsConfig, DemoDataLoader (@Profile("demo"))
│       │   ├── controller/    # REST controllers (/api/*)
│       │   ├── model/         # Donor, BloodRequest, BloodUnitInventory, DispatchLog
│       │   ├── repository/    # Spring Data JPA repositories
│       │   ├── service/       # MatchingService (ABO/Rh compatibility & ranking)
│       │   └── validation/    # InputValidator (normalization & 400 validation)
│       ├── main/resources/    # application.properties
│       └── test/              # JUnit 5 & MockMvc integration tests (H2)
└── frontend/
    ├── index.html             # Home, 3-step guide, compatibility matrix & FAQ
    ├── donor.html             # Volunteer donor registration & blood-type impact preview
    ├── donors.html            # Donor directory (cards/table view, edit modal, CSV)
    ├── request.html           # Blood requests, matching donors, unit tracking & print
    ├── inventory.html         # Cold-storage blood stock & donor follow-up tracker
    ├── dashboard.html         # Live network overview, fulfillment ring & supply bars
    ├── config.js              # API_URL configuration
    ├── script.js              # Shared navigation, accessibility, API & DOM helpers
    └── style.css              # Responsive light/dark & large-text theme
```

## Run the Project

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

To populate sample donors, requests, cold-storage stock, and a follow-up entry on an empty database, enable the `demo` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Configure MySQL and CORS environment variables if your local setup differs from the defaults (`localhost:3306/blood_donation_db`, user `root`, empty password):

```bash
export MYSQLHOST=localhost
export MYSQLPORT=3306
export MYSQLDATABASE=blood_donation_db
export MYSQLUSER=root
export MYSQLPASSWORD=your_password
export CORS_ALLOWED_ORIGINS=http://localhost:5500,http://127.0.0.1:5500
```

### Frontend

Open `frontend/index.html` using VS Code **Live Server**, or serve locally on port `5500`:

```bash
cd frontend
python3 -m http.server 5500
```

Then open `http://localhost:5500` in your browser.

### Docker (Backend)

```bash
cd backend
docker build -t blood-donation-backend .
docker run -p 8080:8080 \
  -e MYSQLHOST=host.docker.internal \
  -e MYSQLDATABASE=blood_donation_db \
  -e MYSQLUSER=root \
  -e MYSQLPASSWORD=your_password \
  blood-donation-backend
```

## Running Tests

The backend test suite runs standalone using an in-memory H2 database (`MODE=MySQL`) and requires no local MySQL instance:

```bash
cd backend
./mvnw test
```

## API Endpoints

### Health & Overview
* `GET /api/health` — Service health check
* `GET /api/dashboard` — Aggregate donor, request, blood-stock, and follow-up metrics

### Donors
* `GET /api/donors` — List donors (optional `?bloodGroup=`, `?city=`, `?available=`, `?eligibleOnly=`)
* `POST /api/donors` — Register a new donor
* `PUT /api/donors/{id}` — Update donor profile details
* `PATCH /api/donors/{id}/availability` — Set or toggle availability
* `POST /api/donors/{id}/donations` — Record a completed donation today and start the 56-day rest period
* `DELETE /api/donors/{id}` — Remove a donor

### Blood Requests & Matching
* `GET /api/requests` — List requests sorted by open status and urgency (optional `?status=`, `?urgency=`)
* `POST /api/requests` — Create a blood request
* `PATCH /api/requests/{id}/fulfill-unit` — Increment collected units (auto-fulfills when target units are reached)
* `PATCH /api/requests/{id}/status` — Update request status (`OPEN`, `FULFILLED`, `CANCELLED`)
* `DELETE /api/requests/{id}` — Delete a request
* `GET /api/match/{bloodGroup}` — Find eligible compatible donors (optional `?city=` parameter prioritizes local donors)

### Blood Stock & Donor Follow-Ups
* `GET /api/inventory` — List stored unit counts and thresholds for all 8 blood groups
* `PATCH /api/inventory/{bloodGroup}` — Adjust stock (`delta`, `unitsAvailable`, `minimumThreshold`)
* `GET /api/dispatches` — List donor follow-ups (optional `?requestId=`, `?status=`)
* `POST /api/dispatches` — Assign an eligible compatible donor to an open blood request
* `PATCH /api/dispatches/{id}/status` — Advance follow-up status (`CONTACTED`, `CONFIRMED`, `COMPLETED`, `DECLINED`)
* `DELETE /api/dispatches/{id}` — Delete a follow-up entry
