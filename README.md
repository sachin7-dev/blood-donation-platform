# Blood Donation Network & Emergency Matching Platform

## Overview

A full-stack Java web application that helps connect blood donors with patients during emergencies.

## Technologies

* Java 21
* Spring Boot 4.0.7
* MySQL
* HTML/CSS/JavaScript
* VS Code
* GitHub

## Features

* Donor registration
* Blood request registration
* Emergency donor matching
* Dashboard analytics
* Search donors by blood group

## Run the project

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

To start with sample donors and hospital requests on an empty database, enable the `demo` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Configure MySQL connection variables if your local setup differs from the defaults (`localhost:3306/blood_donation_db`, user `root`, empty password):

```bash
export MYSQLHOST=localhost
export MYSQLPORT=3306
export MYSQLDATABASE=blood_donation_db
export MYSQLUSER=root
export MYSQLPASSWORD=your_password
export CORS_ALLOWED_ORIGINS=http://localhost:5500,http://127.0.0.1:5500
```

### Frontend

Open `frontend/index.html` using **Live Server** (or serve locally on port `5500`):

```bash
cd frontend
python3 -m http.server 5500
```

## API Endpoints

* `GET /api/health`
* `GET /api/donors` (optional `?bloodGroup=`, `?city=`, `?available=`, `?eligibleOnly=`)
* `POST /api/donors`
* `PUT /api/donors/{id}`
* `PATCH /api/donors/{id}/availability`
* `POST /api/donors/{id}/donations`
* `DELETE /api/donors/{id}`
* `GET /api/requests` (optional `?status=`, `?urgency=`)
* `POST /api/requests`
* `PATCH /api/requests/{id}/fulfill-unit`
* `PATCH /api/requests/{id}/status`
* `DELETE /api/requests/{id}`
* `GET /api/match/{bloodGroup}` (optional `?city=` query parameter to prioritize local compatible donors)
* `GET /api/inventory`
* `PATCH /api/inventory/{bloodGroup}`
* `GET /api/dispatches` (optional `?requestId=`, `?status=`)
* `POST /api/dispatches`
* `PATCH /api/dispatches/{id}/status`
* `DELETE /api/dispatches/{id}`
* `GET /api/dashboard`