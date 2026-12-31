
package com.finsight.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CreditDataAnalyzer {

    public static void main(String[] args) {

        Path filePath = Path.of("data/german.data");

        // Zero-based column indexes
        int[] numericColumns = {1, 4, 7, 10, 12, 15, 17};

        String[] featureNames = {
            "Duration",
            "Credit Amount",
            "Installment Rate",
            "Residence Since",
            "Age",
            "Existing Credits",
            "People Liable"
        };

        try {
            List<String> records = Files.readAllLines(filePath);

            System.out.println("===== NUMERIC FEATURE ANALYSIS =====");

            for (int i = 0; i < numericColumns.length; i++) {

                int column = numericColumns[i];

                double min = Double.MAX_VALUE;
                double max = Double.MIN_VALUE;
                double sum = 0;

                int count = 0;

                for (String record : records) {

                    String[] values = record.trim().split("\\s+");

                    double value = Double.parseDouble(values[column]);

                    min = Math.min(min, value);
                    max = Math.max(max, value);
                    sum += value;
                    count++;
                }

                double average = sum / count;

                System.out.println("\nFeature: " + featureNames[i]);
                System.out.println("Minimum: " + min);
                System.out.println("Maximum: " + max);
                System.out.printf("Average: %.2f%n", average);
            }

        } catch (IOException e) {
            System.err.println("Error reading dataset: " + e.getMessage());
        }
    }
}

