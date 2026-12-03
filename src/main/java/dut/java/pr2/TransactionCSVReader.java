package dut.java.pr2;

import dut.java.pr2.source.DataSource;
import dut.java.pr2.source.FileDataSource;
import dut.java.pr2.source.UrlDataSource;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionCSVReader {
    public static List<Transaction> readTransactions(String filePath) {
        DataSource source = filePath.startsWith("http://") || filePath.startsWith("https://")
                ? new UrlDataSource(filePath)
                : new FileDataSource(Path.of(filePath));
        return readTransactions(source);
    }

    public static List<Transaction> readTransactions(DataSource source) {
        try {
            return parse(source.readLines());
        } catch (IOException e) {
            System.err.println("Не вдалося прочитати дані: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<Transaction> parse(List<String> lines) {
        List<Transaction> transactions = new ArrayList<>();
        for (String line : lines) {
            line = line.strip();
            if (line.startsWith("﻿")) {
                line = line.substring(1);
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] values = line.split(",", 3);
            if (values.length < 3) {
                System.err.println("Пропущено некоректний рядок: " + line);
                continue;
            }
            try {
                transactions.add(new Transaction(values[0].strip(),
                        Double.parseDouble(values[1].strip()), values[2].strip()));
            } catch (NumberFormatException e) {
                System.err.println("Пропущено рядок з некоректною сумою: " + line);
            }
        }
        return transactions;
    }
}
