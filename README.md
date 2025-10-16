# 🩺 MediScan Backend - Spring Boot API

Backend REST API for the MediScan AI skin disease detection system. Built with **Spring Boot**, **MySQL**, and **Google Vertex AI**.

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green) ![MySQL](https://img.shields.io/badge/MySQL-8.0-orange) ![Google Cloud](https://img.shields.io/badge/Google%20Cloud-Vertex%20AI-blue)

---

## 🔗 Related Repository

**Frontend Repository:** [mediscan-ai](https://github.com/nightfury12901/mediscan-ai)

This repository contains only the **backend (Spring Boot API)**. The frontend Next.js application is maintained separately.

---

## 🌟 Features

- RESTful API for skin disease analysis
- Google Vertex AI integration for ML predictions
- MySQL database for patient and diagnosis records
- CORS enabled for Next.js frontend
- Multipart file upload support

---

## 🛠️ Tech Stack

- **Spring Boot 3.x** - Java REST framework
- **MySQL 8.0** - Database
- **Google Vertex AI** - Machine learning predictions
- **Maven** - Dependency management
- **JDBC** - Database connectivity

---

## 📋 Prerequisites

- Java JDK 17+
- MySQL 8.0+
- Maven 3.8+
- Google Cloud Platform account with Vertex AI API enabled

---

## 🚀 Installation & Setup

### 1. Clone the Repository

git clone https://github.com/nightfury12901/mediscan-backend.git
cd mediscan-backend

 

### 2. Configure MySQL Database

CREATE DATABASE skin_disease_db;
USE skin_disease_db;

CREATE TABLE patients (
patient_id INT AUTO_INCREMENT PRIMARY KEY,
name VARCHAR(100) NOT NULL,
age INT,
phone VARCHAR(20),
email VARCHAR(100),
created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE diagnoses (
diagnosis_id INT AUTO_INCREMENT PRIMARY KEY,
patient_id INT NOT NULL,
disease_prediction VARCHAR(100),
confidence_score DOUBLE,
image_path VARCHAR(255),
analysis_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
);

 

### 3. Configure Google Cloud Credentials

export GOOGLE_APPLICATION_CREDENTIALS="/path/to/service-account-key.json"

 

### 4. Update `application.properties`

spring.datasource.url=jdbc:mysql://localhost:3306/skin_disease_db
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

Vertex AI Configuration
vertexai.project.id=your-gcp-project-id
vertexai.location=us-central1
vertexai.endpoint.id=your-endpoint-id

 

### 5. Build and Run

Build
mvn clean install

Run
mvn spring-boot:run

 

Backend will be available at `http://localhost:8080`

---

## 📁 Project Structure

mediscan-backend/
├── src/main/java/com/healthcare/skindetector/
│ ├── api/
│ │ └── SkinDiseaseAPI.java # REST Controllers
│ ├── database/
│ │ └── DatabaseManager.java # MySQL operations
│ ├── models/
│ │ ├── Patient.java
│ │ └── Diagnosis.java
│ └── vertexai/
│ └── VertexAIPredictor.java # AI integration
├── pom.xml
└── application.properties

 

---

## 🎯 API Endpoints

### Patient Management
- `POST /api/patients` - Register new patient
{
"name": "John Doe",
"age": 30,
"phone": "1234567890",
"email": "john@example.com"
}

 

- `GET /api/patients` - Get all patients with latest diagnosis

- `GET /api/patients/{id}/diagnoses` - Get patient diagnosis history

### Disease Analysis
- `POST /api/analyze` - Upload image for AI analysis (multipart/form-data)
- Key: `image` (File)

- `POST /api/diagnoses` - Save diagnosis result
{
"patientId": 1,
"diseasePrediction": "Acne",
"confidenceScore": 0.91,
"imagePath": null
}

 

---

## 🧪 Testing with Postman

### Analyze Image
POST http://localhost:8080/api/analyze
Content-Type: multipart/form-data
Body: form-data
Key: image (File)

 

### Save Patient
POST http://localhost:8080/api/patients
Content-Type: application/json
Body: { "name": "Test", "age": 25, "phone": "123", "email": "test@test.com" }

 

---

## 🔧 Configuration

### CORS Configuration
Frontend URL is whitelisted in `@CrossOrigin`:
@CrossOrigin(origins = "http://localhost:3000")



Update this for production deployment.

---


## 👨‍💻 Author

**Chinmay Mishra**
- Email: cm1372@srmist.edu.in
- GitHub: [@nightfury12901](https://github.com/nightfury12901)

---
