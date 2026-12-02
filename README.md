# Explainable AI-Based Software Defect Prediction

An Explainable Machine Learning Framework for Predicting and Prioritizing Software Defects in Open-Source Java Projects.

## Project Overview

This project aims to identify potentially defective software components using machine learning and software engineering metrics. It combines defect prediction, risk-based prioritization, and SHAP-based explainability to support software quality assurance and testing decisions.

## Current Features

- Software defect prediction using Random Forest.
- Risk-based prioritization of software components.
- Individual SHAP explanations.
- Global SHAP feature importance.
- CSV dataset upload and validation.
- Support for labeled and unlabeled datasets.
- REST API integration between Spring Boot and FastAPI.
- Centralized exception handling.
- Automated unit, controller, HTTP client, and end-to-end regression testing.

## Technology Stack

### Application Backend
- Java 17
- Spring Boot
- Maven
- Apache Commons CSV

### Machine Learning Service
- Python
- FastAPI
- Pandas
- NumPy
- Scikit-learn
- XGBoost
- SHAP
- Joblib

### Testing
- JUnit
- Mockito
- MockMvc
- MockRestServiceServer
- Python Requests

### Planned Technologies
- MySQL
- Spring Data JPA
- Hibernate
- Flyway
- Web-based frontend

## System Architecture

```text
User Interface (Planned)
          |
     Spring Boot
          |
       FastAPI
          |
 Machine Learning + SHAP
```

Spring Boot acts as the main application backend, while FastAPI provides machine learning and explainability services.

## Initial Experimental Results

Dataset: Apache Ant 1.7

| Property | Value |
|---|---:|
| Total components | 745 |
| Software metrics | 20 |
| Defective components | 166 |
| Non-defective components | 579 |
| Training samples | 596 |
| Held-out testing samples | 149 |
| Classification threshold | 0.40 |

### Random Forest Held-out Test Performance

| Metric | Value |
|---|---:|
| Accuracy | 81.88% |
| Precision | 58.33% |
| Recall | 63.64% |
| F1-score | 60.87% |
| ROC-AUC | 0.8109 |
| Average Precision | 0.5671 |

These are initial within-project results and do not establish cross-project generalization.

## Project Structure

```text
Software_Defect_Detection/
├── backend/
├── dataset/
├── models/
├── notebooks/
├── results/
├── src/
├── requirements.txt
├── .gitignore
└── README.md
```

## Running the Application

### Prerequisites

- Java 17
- Maven
- Python
- Required Python packages
- Compatible trained model artifacts

The reference dataset and trained model must be available locally at the expected paths. Some artifacts may be excluded from Git due to redistribution or storage considerations.

### Start the Python ML Service

From the project root:

```bash
python -m pip install -r requirements.txt
python -m uvicorn main:app --app-dir src --port 8000
```

API documentation:

http://localhost:8000/docs

### Start the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```

Backend health endpoint:

http://localhost:8080/api/health

## Automated Testing

Run Java tests from the backend directory:

```bash
mvn test
```

Run end-to-end backend tests from the project root with both services running and the required dataset and model artifacts available:

```bash
python src/generate_csv_test_files.py
python src/test_backend_e2e.py
```

## Development Roadmap

### Version 1 — CSV-Based Defect Analysis

- [x] Initial machine learning research
- [x] Standalone ML pipeline
- [x] FastAPI service
- [x] Spring Boot integration
- [x] CSV upload and validation
- [x] Centralized exception handling
- [x] Automated backend testing
- [ ] Database integration
- [ ] Multi-project dataset preparation
- [ ] Four-model training and comparison
- [ ] Frontend dashboard
- [ ] Independent research validation
- [ ] Final documentation

### Version 2 — Automatic Metrics Extraction

- Java project upload.
- Reusable software metrics extraction module.
- Metric compatibility validation.
- Integration with the existing prediction pipeline.

### Version 3 — Repository-Based Analysis

- Git repository integration.
- Automated metrics extraction from repository revisions.
- Repository-based defect analysis.

The detailed scope of Version 3 will be finalized after Version 2.

## Academic Context

Developed as an M.Tech Software Engineering major project at Jawaharlal Nehru Technological University Hyderabad (JNTUH).

## Project Status

Under active development. Initial backend and machine learning integration completed.