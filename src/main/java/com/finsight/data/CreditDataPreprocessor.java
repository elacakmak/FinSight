package com.finsight.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class CreditDataPreprocessor {

    private static final int[] NUMERIC_COLUMNS = {
        1, 4, 7, 10, 12, 15, 17
    };

    private static final int[] CATEGORICAL_COLUMNS = {
        0, 2, 3, 5, 6, 8, 9, 11, 13, 14, 16, 18, 19
    };

    public static void main(String[] args) {

        Path inputPath = Path.of("data/german.data");
        Path outputPath = Path.of("data/credit_processed.csv");

        try {
            List<String> records = Files.readAllLines(inputPath);

            List<String[]> data = new ArrayList<>();

            for (String record : records) {
                String[] values = record.trim().split("\\s+");

                if (values.length == 21) {
                    data.add(values);
                }
            }

            // Discover categorical values
            List<Set<String>> categories = new ArrayList<>();

            for (int column : CATEGORICAL_COLUMNS) {
                Set<String> uniqueValues = new TreeSet<>();

                for (String[] row : data) {
                    uniqueValues.add(row[column]);
                }

                categories.add(uniqueValues);
            }

            // Create CSV header
            List<String> header = new ArrayList<>();

            for (int column : NUMERIC_COLUMNS) {
                header.add("numeric_" + column);
            }

            for (int i = 0; i < CATEGORICAL_COLUMNS.length; i++) {
                int column = CATEGORICAL_COLUMNS[i];

                for (String category : categories.get(i)) {
                    header.add("feature_" + column + "_" + category);
                }
            }

            header.add("default");

            List<String> output = new ArrayList<>();
            output.add(String.join(",", header));

            // Transform each record
            for (String[] row : data) {

                List<String> transformed = new ArrayList<>();

                // Numeric features
                for (int column : NUMERIC_COLUMNS) {
                    transformed.add(row[column]);
                }

                // One-Hot Encoding
                for (int i = 0; i < CATEGORICAL_COLUMNS.length; i++) {

                    int column = CATEGORICAL_COLUMNS[i];

                    for (String category : categories.get(i)) {

                        if (row[column].equals(category)) {
                            transformed.add("1");
                        } else {
                            transformed.add("0");
                        }
                    }
                }

                // Target: 1 = default, 0 = no default
                int target = Integer.parseInt(row[20]);
                transformed.add(target == 2 ? "1" : "0");

                output.add(String.join(",", transformed));
            }

            Files.write(outputPath, output);

            System.out.println("===== ONE-HOT ENCODING =====");
            System.out.println("Original records: " + data.size());
            System.out.println("Numeric features: "
                    + NUMERIC_COLUMNS.length);
            System.out.println("Categorical fields: "
                    + CATEGORICAL_COLUMNS.length);
            System.out.println("Encoded features: "
                    + (header.size() - 1));
            System.out.println("Output file: " + outputPath);
            System.out.println("Preprocessing completed!");

        } catch (IOException e) {
            System.err.println("Preprocessing error: "
                    + e.getMessage());
        }
    }
}
