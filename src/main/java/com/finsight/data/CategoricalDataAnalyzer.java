package com.finsight.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CategoricalDataAnalyzer {

    public static void main(String[] args) {

        Path filePath = Path.of("data/german.data");

        int[] columns = {0, 2, 3, 5, 6};

        String[] featureNames = {
            "Checking Account Status",
            "Credit History",
            "Credit Purpose",
            "Savings Account",
            "Employment Status"
        };

        try {
            List<String> records = Files.readAllLines(filePath);

            for (int i = 0; i < columns.length; i++) {

                Map<String, Integer> counts = new TreeMap<>();

                for (String record : records) {

                    String[] values = record.trim().split("\\s+");

                    String category = values[columns[i]];

                    counts.put(
                        category,
                        counts.getOrDefault(category, 0) + 1
                    );
                }

                System.out.println(
                    "\nFeature: " + featureNames[i]
                );

                for (Map.Entry<String, Integer> entry
                        : counts.entrySet()) {

                    System.out.println(
                        entry.getKey() + " : " + entry.getValue()
                    );
                }
            }

        } catch (IOException e) {
            System.err.println(
                "Error reading dataset: " + e.getMessage()
            );
        }
    }
}

