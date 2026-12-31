# Finsight – Credit Risk Intelligence

Finsight is a machine learning-based credit risk classification application that evaluates applicant information and predicts whether an applicant belongs to the Good Credit or Bad Credit category.

The application combines a Java Spring Boot backend, a React frontend, a PostgreSQL database, and a Logistic Regression classification model.

## Features

- Credit risk classification using machine learning
- Applicant information form with 20 input fields
- 61-feature model input generated through numerical and categorical encoding
- Good Credit and Bad Credit predictions
- Bad Credit probability and configurable decision threshold
- Prediction history stored in PostgreSQL
- Analytics dashboard showing recorded classification distributions
- Input validation and API error handling

## Technologies Used

**Backend**
- Java 21
- Spring Boot
- Spring Data JPA
- Maven

**Frontend**
- React
- JavaScript
- Vite
- CSS

**Database**
- PostgreSQL

**Machine Learning**
- Smile 4.4.2
- Logistic Regression
- Standardization
- Random oversampling

## Dataset

The model uses the German Credit dataset from the UCI Machine Learning Repository.

- Original records: 1,000
- Good Credit records: 700
- Bad Credit records: 300
- Input features after preprocessing: 61

Categorical features are converted into binary one-hot encoded columns. Seven numerical features are standardized before model training and prediction.

## Machine Learning Model

Finsight uses Logistic Regression for binary credit classification.

The model produces a probability estimate for the Bad Credit class. A decision threshold of 0.40 is currently used:

- Probability below 0.40: Good Credit
- Probability equal to or above 0.40: Bad Credit

Random oversampling is applied to balance the training classes.

## Model Evaluation

A separate held-out evaluation experiment produced the following results:

| Metric | Result |
|---|---:|
| Accuracy | 72.00% |
| Bad Credit Precision | 52.17% |
| Bad Credit Recall | 80.00% |
| Bad Credit F1-score | 63.16% |
| Test records | 150 |

These metrics belong to the separate evaluation experiment and should not be interpreted as a live performance guarantee for every prediction.

## System Architecture

The application follows a frontend-backend architecture:

1. The React frontend collects applicant information.
2. The frontend converts the form values into a 61-feature vector.
3. The Spring Boot REST API receives the feature vector.
4. The Logistic Regression model generates a classification and probability estimate.
5. The prediction is stored in PostgreSQL.
6. The frontend displays the result and updates the assessment history.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/credit-risk/test` | Checks backend availability |
| POST | `/api/credit-risk/predict` | Generates a credit classification |
| GET | `/api/credit-risk/history` | Retrieves previous assessments |

### Prediction Request

The prediction endpoint accepts a JSON object containing 61 numerical features.

## Installation and Setup

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL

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

Configure the database connection in the backend application settings.

### 3. Run the backend

From the project root:

```bash
./mvnw spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 4. Run the frontend

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs at:

`http://localhost:5173`

## Project Limitations

- The model is trained on a relatively small historical dataset.
- The classification represents the German Credit dataset's creditworthiness labels, not a verified real-world default probability.
- Model predictions should not be treated as financial decisions or guarantees.
- The decision threshold may affect the balance between false positives and false negatives.
- Further validation on independent and more representative datasets would be needed before real-world use.

## License

License information and dataset attribution should be reviewed before public distribution.