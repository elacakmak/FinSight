package com.finsight.service;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import smile.classification.LogisticRegression;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class CreditRiskService {

    private static final Path DATASET_PATH =
            Path.of("data/credit_processed.csv");

    private static final int NUMERIC_FEATURES = 7;
    private static final int EXPECTED_FEATURES = 61;
    private static final double RISK_THRESHOLD = 0.40;

    private LogisticRegression model;

    private double[] means;
    private double[] standardDeviations;

    // Train the model once when Spring Boot starts
    @PostConstruct
    public void trainModel() {

        try {

            List<String> lines =
                    Files.readAllLines(DATASET_PATH);

            List<double[]> features = new ArrayList<>();
            List<Integer> labels = new ArrayList<>();

            // Read processed dataset
            for (int i = 1; i < lines.size(); i++) {

                String[] values = lines.get(i).split(",");

                if (values.length != EXPECTED_FEATURES + 1) {
                    continue;
                }

                double[] row = new double[EXPECTED_FEATURES];

                for (int j = 0; j < EXPECTED_FEATURES; j++) {
                    row[j] = Double.parseDouble(values[j]);
                }

                int label = Integer.parseInt(
                        values[EXPECTED_FEATURES]
                );

                features.add(row);
                labels.add(label);
            }

            if (features.isEmpty()) {
                throw new IllegalStateException(
                        "No training records found."
                );
            }

            // Calculate standardization values
            means = new double[NUMERIC_FEATURES];
            standardDeviations =
                    new double[NUMERIC_FEATURES];

            for (int j = 0; j < NUMERIC_FEATURES; j++) {

                double sum = 0;

                for (double[] row : features) {
                    sum += row[j];
                }

                means[j] = sum / features.size();

                double squaredDifferences = 0;

                for (double[] row : features) {

                    double difference = row[j] - means[j];

                    squaredDifferences +=
                            difference * difference;
                }

                standardDeviations[j] =
                        Math.sqrt(
                                squaredDifferences / features.size()
                        );
            }

            // Standardize numeric features
            for (double[] row : features) {
                standardize(row);
            }

            // Prepare data for oversampling
            List<double[]> balancedFeatures =
                    new ArrayList<>();

            List<Integer> balancedLabels =
                    new ArrayList<>();

            List<double[]> badCreditRecords =
                    new ArrayList<>();

            int goodCount = 0;
            int badCount = 0;

            for (int i = 0; i < features.size(); i++) {

                double[] row = features.get(i);
                int label = labels.get(i);

                balancedFeatures.add(row.clone());
                balancedLabels.add(label);

                if (label == 0) {

                    goodCount++;

                } else {

                    badCount++;
                    badCreditRecords.add(row.clone());
                }
            }

            // Random oversampling of Bad Credit records
            Random random = new Random(42);

            while (badCount < goodCount) {

                int randomIndex =
                        random.nextInt(badCreditRecords.size());

                double[] selectedRecord =
                        badCreditRecords.get(randomIndex);

                balancedFeatures.add(selectedRecord.clone());
                balancedLabels.add(1);

                badCount++;
            }

            // Shuffle training data
            List<Integer> indices = new ArrayList<>();

            for (int i = 0; i < balancedFeatures.size(); i++) {
                indices.add(i);
            }

            Collections.shuffle(indices, random);

            double[][] xTrain =
                    new double[indices.size()][];

            int[] yTrain =
                    new int[indices.size()];

            for (int i = 0; i < indices.size(); i++) {

                int index = indices.get(i);

                xTrain[i] = balancedFeatures.get(index);
                yTrain[i] = balancedLabels.get(index);
            }

            // Train Logistic Regression
            model = LogisticRegression.fit(xTrain, yTrain);

            System.out.println(
                    "===== FINSIGHT SERVICE INITIALIZED ====="
            );

            System.out.println(
                    "Original records: " + features.size()
            );

            System.out.println(
                    "Features: " + EXPECTED_FEATURES
            );

            System.out.println(
                    "Good Credit records: " + goodCount
            );

            System.out.println(
                    "Bad Credit records after oversampling: "
                            + badCount
            );

            System.out.println(
                    "Model training completed successfully!"
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Could not read credit dataset: "
                            + e.getMessage(), e
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Could not initialize credit risk model: "
                            + e.getMessage(), e
            );
        }
    }

    // Predict credit risk for a new customer
    public Map<String, Object> predict(double[] inputFeatures) {

        if (model == null) {
            throw new IllegalStateException(
                    "Credit risk model is not initialized."
            );
        }

        if (inputFeatures == null
                || inputFeatures.length != EXPECTED_FEATURES) {

            throw new IllegalArgumentException(
                    "Exactly 61 features are required."
            );
        }

        double[] input = inputFeatures.clone();

        for (double value : input) {

            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Features must contain valid numbers."
                );
            }
        }

        // Apply the same standardization used during training
        standardize(input);

        // Get prediction probabilities
        double[] probabilities = new double[2];

        model.predict(input, probabilities);

        double badCreditProbability = probabilities[1];

        // Apply selected threshold
        boolean isBadCredit =
                badCreditProbability >= RISK_THRESHOLD;

        double riskScore =
                badCreditProbability * 100;

        // Prepare API response
        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "prediction",
                isBadCredit ? "Bad Credit" : "Good Credit"
        );

        response.put(
                "riskScore",
                Math.round(riskScore * 100.0) / 100.0
        );

        response.put(
                "badCreditProbability",
                Math.round(badCreditProbability * 10000.0)
                        / 10000.0
        );

        response.put(
                "threshold",
                RISK_THRESHOLD
        );

        return response;
    }

    // Standardize the first seven numeric features
    private void standardize(double[] row) {

        for (int j = 0; j < NUMERIC_FEATURES; j++) {

            if (standardDeviations[j] != 0) {

                row[j] =
                        (row[j] - means[j])
                        / standardDeviations[j];
            }
        }
    }
}

