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
mvn spring-boot:run
```

### Frontend

Open `frontend/index.html` using **Live Server**.

## API Endpoints

* `GET /health`
* `GET /donors`
* `POST /donors`
* `GET /requests`
* `POST /requests`
* `GET /match/{bloodGroup}`
* `GET /dashboard`