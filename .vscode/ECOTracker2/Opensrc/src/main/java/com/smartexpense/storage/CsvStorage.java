package com.smartexpense.storage;

import com.smartexpense.model.Transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {

    private final Path file = Paths.get(
        System.getProperty("user.home"),
        ".smart-expense-tracker",
        "transactions.csv"
    );

    public List<Transaction> load() throws IOException {

        List<Transaction> result = new ArrayList<>();

        if (!Files.exists(file)) {
            return result;
        }

        List<String> lines = Files.readAllLines(
            file, StandardCharsets.UTF_8
        );

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            try {

                List<String> fields = parseCsvLine(line);

                if (fields.size() != 6) {
                    continue;
                }

                Transaction transaction = new Transaction(
                    fields.get(0),
                    LocalDate.parse(fields.get(1)),
                    Transaction.Type.valueOf(fields.get(2)),
                    fields.get(3),
                    fields.get(4),
                    new BigDecimal(fields.get(5))
                );

                result.add(transaction);

            } catch (RuntimeException e) {
                System.err.println(
                    "Skipping invalid CSV row: " + (i + 1)
                );
            }
        }

        return result;
    }

    public void save(List<Transaction> transactions)
            throws IOException {

        Files.createDirectories(file.getParent());

        List<String> lines = new ArrayList<>();

        lines.add(
            "id,date,type,category,description,amount"
        );

        for (Transaction t : transactions) {

            lines.add(
                csv(t.getId()) + "," +
                csv(t.getDate().toString()) + "," +
                csv(t.getType().name()) + "," +
                csv(t.getCategory()) + "," +
                csv(t.getDescription()) + "," +
                csv(t.getAmount().toPlainString())
            );
        }

        Files.write(
            file,
            lines,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public String getFileLocation() {
        return file.toAbsolutePath().toString();
    }

    private String csv(String value) {

        return "\"" +
            value.replace("\"", "\"\"") +
            "\"";
    }

    private List<String> parseCsvLine(String line) {

        List<String> fields = new ArrayList<>();

        StringBuilder current = new StringBuilder();

        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    quoted = !quoted;
                }

            } else if (ch == ',' && !quoted) {

                fields.add(current.toString());
                current.setLength(0);

            } else {
                current.append(ch);
            }
        }

        fields.add(current.toString());

        return fields;
    }
}