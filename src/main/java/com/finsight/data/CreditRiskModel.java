package com.finsight.data;

import smile.classification.LogisticRegression;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

public class CreditRiskModel {

    private static final int NUMERIC_FEATURES = 7;

    public static void main(String[] args) {

        Path filePath = Path.of("data/credit_processed.csv");

        try {

            // =====================================
            // 1. READ DATASET
            // =====================================

            List<String> lines = Files.readAllLines(filePath);

            List<double[]> features = new ArrayList<>();
            List<Integer> labels = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                String[] values = lines.get(i).split(",");

                double[] row = new double[values.length - 1];

                for (int j = 0; j < values.length - 1; j++) {
                    row[j] = Double.parseDouble(values[j]);
                }

                int label = Integer.parseInt(
                        values[values.length - 1]
                );

                features.add(row);
                labels.add(label);
            }

            System.out.println("===== FINSIGHT CREDIT RISK MODEL =====");
            System.out.println("Total records: " + features.size());
            System.out.println("Feature count: " + features.get(0).length);

            Set<Integer> uniqueLabels = new TreeSet<>(labels);
            System.out.println("Target labels: " + uniqueLabels);

            // =====================================
            // 2. STRATIFIED TRAIN-VALIDATION-TEST SPLIT
            // =====================================

            List<Integer> goodIndices = new ArrayList<>();
            List<Integer> badIndices = new ArrayList<>();

            for (int i = 0; i < labels.size(); i++) {

                if (labels.get(i) == 0) {
                    goodIndices.add(i);
                } else {
                    badIndices.add(i);
                }
            }

            Random random = new Random(42);

            Collections.shuffle(goodIndices, random);
            Collections.shuffle(badIndices, random);

            List<double[]> xTrainList = new ArrayList<>();
            List<Integer> yTrainList = new ArrayList<>();

            List<double[]> xValidationList = new ArrayList<>();
            List<Integer> yValidationList = new ArrayList<>();

            List<double[]> xTestList = new ArrayList<>();
            List<Integer> yTestList = new ArrayList<>();

            List<List<Integer>> classIndices = new ArrayList<>();
            classIndices.add(goodIndices);
            classIndices.add(badIndices);

            for (List<Integer> indices : classIndices) {

                int trainEnd = (int) (indices.size() * 0.70);
                int validationEnd = (int) (indices.size() * 0.85);

                for (int i = 0; i < indices.size(); i++) {

                    int index = indices.get(i);

                    if (i < trainEnd) {

                        xTrainList.add(features.get(index).clone());
                        yTrainList.add(labels.get(index));

                    } else if (i < validationEnd) {

                        xValidationList.add(features.get(index).clone());
                        yValidationList.add(labels.get(index));

                    } else {

                        xTestList.add(features.get(index).clone());
                        yTestList.add(labels.get(index));
                    }
                }
            }

            // Shuffle each partition
            shufflePartition(xTrainList, yTrainList, random);
            shufflePartition(xValidationList, yValidationList, random);
            shufflePartition(xTestList, yTestList, random);

            // Convert lists to arrays
            double[][] xTrain =
                    xTrainList.toArray(new double[0][]);

            int[] yTrain = yTrainList.stream()
                    .mapToInt(Integer::intValue)
                    .toArray();

            double[][] xValidation =
                    xValidationList.toArray(new double[0][]);

            int[] yValidation = yValidationList.stream()
                    .mapToInt(Integer::intValue)
                    .toArray();

            double[][] xTest =
                    xTestList.toArray(new double[0][]);

            int[] yTest = yTestList.stream()
                    .mapToInt(Integer::intValue)
                    .toArray();

            System.out.println("\n===== DATA SPLIT =====");
            System.out.println("Training records: " + xTrain.length);
            System.out.println("Validation records: " + xValidation.length);
            System.out.println("Testing records: " + xTest.length);

            // =====================================
            // 3. STANDARDIZATION
            // =====================================

            double[] means = new double[NUMERIC_FEATURES];
            double[] standardDeviations =
                    new double[NUMERIC_FEATURES];

            // Calculate means using training data only
            for (int j = 0; j < NUMERIC_FEATURES; j++) {

                double sum = 0;

                for (int i = 0; i < xTrain.length; i++) {
                    sum += xTrain[i][j];
                }

                means[j] = sum / xTrain.length;
            }

            // Calculate standard deviations
            for (int j = 0; j < NUMERIC_FEATURES; j++) {

                double sumSquaredDifferences = 0;

                for (int i = 0; i < xTrain.length; i++) {

                    double difference =
                            xTrain[i][j] - means[j];

                    sumSquaredDifferences +=
                            difference * difference;
                }

                standardDeviations[j] =
                        Math.sqrt(
                                sumSquaredDifferences / xTrain.length
                        );
            }

            // Apply training statistics to all partitions
            standardize(xTrain, means, standardDeviations);
            standardize(xValidation, means, standardDeviations);
            standardize(xTest, means, standardDeviations);

            System.out.println("\nStandardization completed!");
            System.out.println("Numeric features standardized: "
                    + NUMERIC_FEATURES);
            System.out.println("Categorical features unchanged: "
                    + (features.get(0).length - NUMERIC_FEATURES));

            // =====================================
            // 4. RANDOM OVERSAMPLING
            // TRAINING DATA ONLY
            // =====================================

            List<double[]> balancedXTrain = new ArrayList<>();
            List<Integer> balancedYTrain = new ArrayList<>();

            List<double[]> badCreditRecords = new ArrayList<>();

            int goodCount = 0;
            int badCount = 0;

            for (int i = 0; i < xTrain.length; i++) {

                balancedXTrain.add(xTrain[i].clone());
                balancedYTrain.add(yTrain[i]);

                if (yTrain[i] == 0) {

                    goodCount++;

                } else {

                    badCount++;
                    badCreditRecords.add(xTrain[i].clone());
                }
            }

            System.out.println("\n===== BEFORE OVERSAMPLING =====");
            System.out.println("Good Credit: " + goodCount);
            System.out.println("Bad Credit: " + badCount);

            while (badCount < goodCount) {

                int randomIndex =
                        random.nextInt(badCreditRecords.size());

                double[] selectedRecord =
                        badCreditRecords.get(randomIndex);

                balancedXTrain.add(selectedRecord.clone());
                balancedYTrain.add(1);

                badCount++;
            }

            // Shuffle balanced training data
            shufflePartition(balancedXTrain, balancedYTrain, random);

            double[][] xBalancedTrain =
                    balancedXTrain.toArray(new double[0][]);

            int[] yBalancedTrain = balancedYTrain.stream()
                    .mapToInt(Integer::intValue)
                    .toArray();

            System.out.println("\n===== AFTER OVERSAMPLING =====");
            System.out.println("Good Credit: " + goodCount);
            System.out.println("Bad Credit: " + badCount);
            System.out.println("Balanced training records: "
                    + xBalancedTrain.length);

            // =====================================
            // 5. TRAIN LOGISTIC REGRESSION
            // =====================================

            LogisticRegression model =
                    LogisticRegression.fit(
                            xBalancedTrain,
                            yBalancedTrain
                    );

            System.out.println("\nModel training completed!");

            // =====================================
            // 6. VALIDATION THRESHOLD TUNING
            // =====================================

            double[] thresholds = {
                0.30, 0.40, 0.50, 0.60, 0.70
            };

            double bestThreshold = 0.50;
            double bestF1 = -1;

            System.out.println("\n===== VALIDATION THRESHOLD TUNING =====");

            System.out.printf(
                    "%-12s %-12s %-12s %-12s %-12s%n",
                    "Threshold", "Accuracy", "Precision",
                    "Recall", "F1-score"
            );

            for (double threshold : thresholds) {

                int truePositive = 0;
                int trueNegative = 0;
                int falsePositive = 0;
                int falseNegative = 0;

                for (int i = 0; i < xValidation.length; i++) {

                    double[] probabilities = new double[2];

                    model.predict(xValidation[i], probabilities);

                    double badCreditProbability = probabilities[1];

                    int prediction =
                            badCreditProbability >= threshold ? 1 : 0;

                    int actual = yValidation[i];

                    if (actual == 1 && prediction == 1) {
                        truePositive++;
                    } else if (actual == 0 && prediction == 0) {
                        trueNegative++;
                    } else if (actual == 0 && prediction == 1) {
                        falsePositive++;
                    } else if (actual == 1 && prediction == 0) {
                        falseNegative++;
                    }
                }

                double accuracy =
                        (double) (truePositive + trueNegative)
                        / yValidation.length;

                double precision =
                        truePositive + falsePositive == 0
                        ? 0
                        : (double) truePositive
                        / (truePositive + falsePositive);

                double recall =
                        truePositive + falseNegative == 0
                        ? 0
                        : (double) truePositive
                        / (truePositive + falseNegative);

                double f1 =
                        precision + recall == 0
                        ? 0
                        : 2 * precision * recall
                        / (precision + recall);

                System.out.printf(
                        "%-12.2f %-12.4f %-12.4f %-12.4f %-12.4f%n",
                        threshold, accuracy, precision, recall, f1
                );

                if (f1 > bestF1) {
                    bestF1 = f1;
                    bestThreshold = threshold;
                }
            }

            System.out.println("\n===== SELECTED THRESHOLD =====");
            System.out.printf("Best validation threshold: %.2f%n",
                    bestThreshold);
            System.out.printf("Validation Bad Credit F1: %.4f%n",
                    bestF1);

            // =====================================
            // 7. FINAL TEST EVALUATION
            // =====================================

            int truePositive = 0;
            int trueNegative = 0;
            int falsePositive = 0;
            int falseNegative = 0;

            for (int i = 0; i < xTest.length; i++) {

                double[] probabilities = new double[2];

                model.predict(xTest[i], probabilities);

                int prediction =
                        probabilities[1] >= bestThreshold ? 1 : 0;

                int actual = yTest[i];

                if (actual == 1 && prediction == 1) {
                    truePositive++;
                } else if (actual == 0 && prediction == 0) {
                    trueNegative++;
                } else if (actual == 0 && prediction == 1) {
                    falsePositive++;
                } else if (actual == 1 && prediction == 0) {
                    falseNegative++;
                }
            }

            // Calculate final test metrics
            double accuracy =
                    (double) (truePositive + trueNegative)
                    / yTest.length * 100;

            double precision =
                    truePositive + falsePositive == 0
                    ? 0
                    : (double) truePositive
                    / (truePositive + falsePositive);

            double recall =
                    truePositive + falseNegative == 0
                    ? 0
                    : (double) truePositive
                    / (truePositive + falseNegative);

            double f1 =
                    precision + recall == 0
                    ? 0
                    : 2 * precision * recall
                    / (precision + recall);

            System.out.println("\n===== FINAL TEST RESULTS =====");

            System.out.println("Training records before oversampling: "
                    + xTrain.length);
            System.out.println("Training records after oversampling: "
                    + xBalancedTrain.length);
            System.out.println("Validation records: " + xValidation.length);
            System.out.println("Testing records: " + xTest.length);

            System.out.printf("Selected threshold: %.2f%n",
                    bestThreshold);

            System.out.printf("Accuracy: %.2f%%%n", accuracy);
            System.out.printf("Bad Credit Precision: %.4f%n", precision);
            System.out.printf("Bad Credit Recall: %.4f%n", recall);
            System.out.printf("Bad Credit F1-score: %.4f%n", f1);

            System.out.println("\n===== FINAL CONFUSION MATRIX =====");
            System.out.println("                 Predicted");
            System.out.println("                 Good    Bad");

            System.out.printf("Actual Good      %-7d %d%n",
                    trueNegative, falsePositive);

            System.out.printf("Actual Bad       %-7d %d%n",
                    falseNegative, truePositive);

            System.out.println("\n===== FINSIGHT MODEL COMPLETED =====");

        } catch (IOException e) {

            System.err.println("Dataset error: " + e.getMessage());

        } catch (Exception e) {

            System.err.println("Model error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================
    // HELPER METHODS
    // =====================================

    private static void standardize(
            double[][] data,
            double[] means,
            double[] standardDeviations) {

        for (int i = 0; i < data.length; i++) {

            for (int j = 0; j < NUMERIC_FEATURES; j++) {

                if (standardDeviations[j] != 0) {

                    data[i][j] =
                            (data[i][j] - means[j])
                            / standardDeviations[j];
                }
            }
        }
    }

    private static void shufflePartition(
            List<double[]> features,
            List<Integer> labels,
            Random random) {

        List<Integer> order = new ArrayList<>();

        for (int i = 0; i < features.size(); i++) {
            order.add(i);
        }

        Collections.shuffle(order, random);

        List<double[]> shuffledFeatures = new ArrayList<>();
        List<Integer> shuffledLabels = new ArrayList<>();

        for (int index : order) {
            shuffledFeatures.add(features.get(index));
            shuffledLabels.add(labels.get(index));
        }

        features.clear();
        features.addAll(shuffledFeatures);

        labels.clear();
        labels.addAll(shuffledLabels);
    }
}
