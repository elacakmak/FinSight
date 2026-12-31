# Finsight

**Machine Learning-Based Credit Risk Classification**

Finsight is a web application that classifies credit risk based on applicant information. It combines a Java Spring Boot backend, a React frontend, and a machine learning model to provide credit risk predictions through an interactive dashboard.

## Overview

The application takes structured applicant information and processes it through a trained classification model. It returns a predicted credit category together with a risk score and the model's estimated probability for the Bad Credit class.

The project uses the German Credit dataset as its data source.

## Features

- Credit risk classification based on applicant information
- Interactive dashboard for submitting credit assessments
- Risk score and Bad Credit probability display
- Assessment history stored in PostgreSQL
- REST API for communication between the frontend and backend
- Data preprocessing and categorical feature encoding

## Tech Stack

**Backend**
- Java 21
- Spring Boot
- Maven
- Spring Data JPA
- PostgreSQL
- Smile Machine Learning

**Frontend**
- React
- Vite
- JavaScript
- CSS

## Machine Learning

The classification pipeline uses the German Credit dataset.

The preprocessing workflow includes:
- Handling numerical and categorical attributes
- One-hot encoding of categorical features
- Standardization of numerical features
- Class balancing through oversampling
- Logistic Regression for classification

The model produces a classification and a probability estimate for the Bad Credit class. A configurable decision threshold is used to determine the predicted category.

**Note:** The model output is an experimental classification based on the dataset. It should not be interpreted as a verified real-world probability of loan default or used as the sole basis for financial decisions.

## Project Structure

```text
FinSight/
├── src/
│   └── main/
│       ├── java/com/finsight/
│       │   ├── controller/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
├── frontend/
│   ├── public/
│   └── src/
├── data/
├── mvnw
├── pom.xml
└── README.md
```

The `data/` directory is excluded from version control. The required dataset and processed data files must be provided locally before running the application.

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java 21 or later
- Node.js and npm
- PostgreSQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/elacakmak/FinSight.git
cd FinSight
```

### 2. Configure PostgreSQL

Create a PostgreSQL database named:

```sql
CREATE DATABASE finsight_db;
```

Configure the following environment variables before starting the backend:

```text
DB_URL=jdbc:postgresql://localhost:5432/finsight_db
DB_USERNAME=your_postgresql_username
DB_PASSWORD=your_postgresql_password
```

Do not commit database passwords or other credentials to the repository.

### 3. Prepare the dataset

Place the required German Credit dataset and the processed dataset files in the local `data/` directory.

The backend expects the processed file at:

```text
data/credit_processed.csv
```

### 4. Run the backend

From the project root:

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 5. Run the frontend

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend is available at:

```text
http://localhost:5173
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/credit-risk/test` | Checks backend availability |
| POST | `/api/credit-risk/predict` | Generates a credit risk prediction |
| GET | `/api/credit-risk/history` | Retrieves previous assessments |

## Dataset

This project uses the **Statlog (German Credit Data)** dataset from the UCI Machine Learning Repository.

Dataset reference: [UCI Machine Learning Repository – Statlog (German Credit Data)](https://archive.ics.uci.edu/dataset/144/statlog+german+credit+data)

## Future Improvements

- Model performance evaluation and comparison
- Additional classification algorithms
- Improved input validation and error handling
- Model explainability and feature importance
- Deployment of the application

## Disclaimer

Finsight is an educational and portfolio project developed to explore machine learning-based classification and full-stack application development. Its predictions are not financial advice and are not intended for real-world lending decisions.

---

