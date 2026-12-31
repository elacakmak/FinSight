package com.finsight.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GermanCreditDataLoader {

    public static void main(String[] args) {

        Path filePath = Path.of("data/german.data");

        try {
            List<String> records = Files.readAllLines(filePath);

            int goodCredit = 0;
            int badCredit = 0;
            int invalidRecords = 0;

            for (String record : records) {

                String[] values = record.trim().split("\\s+");

                if (values.length != 21) {
                    invalidRecords++;
                    continue;
                }

                String target = values[20];

                if (target.equals("1")) {
                    goodCredit++;
                } else if (target.equals("2")) {
                    badCredit++;
                } else {
                    invalidRecords++;
                }
            }

            System.out.println("===== CREDIT DATA ANALYSIS =====");
            System.out.println("Total records: " + records.size());
            System.out.println("Good Credit: " + goodCredit);
            System.out.println("Bad Credit: " + badCredit);
            System.out.println("Invalid records: " + invalidRecords);

            System.out.printf("Good Credit Percentage: %.2f%%%n",
                    goodCredit * 100.0 / records.size());

            System.out.printf("Bad Credit Percentage: %.2f%%%n",
                    badCredit * 100.0 / records.size());

        } catch (IOException e) {
            System.err.println("Error reading dataset: " + e.getMessage());
        }
    }
}


