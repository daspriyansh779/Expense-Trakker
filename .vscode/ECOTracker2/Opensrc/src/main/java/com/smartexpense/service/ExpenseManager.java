package com.smartexpense.service;

import com.smartexpense.model.Transaction;
import com.smartexpense.storage.CsvStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExpenseManager {

    private final CsvStorage storage;

    private final List<Transaction> transactions =
            new ArrayList<>();

    public ExpenseManager(CsvStorage storage)
            throws IOException {

        this.storage = storage;

        transactions.addAll(storage.load());
    }

    public List<Transaction> getTransactions() {

        List<Transaction> copy =
                new ArrayList<>(transactions);

        copy.sort(
            Comparator.comparing(Transaction::getDate)
                      .reversed()
        );

        return copy;
    }

    public void add(Transaction transaction)
            throws IOException {

        transactions.add(transaction);

        storage.save(transactions);
    }

    public void delete(String id)
            throws IOException {

        transactions.removeIf(
            t -> t.getId().equals(id)
        );

        storage.save(transactions);
    }

    public BigDecimal getTotal(Transaction.Type type) {

        return transactions.stream()

            .filter(t -> t.getType() == type)

            .map(Transaction::getAmount)

            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getBalance() {

        return getTotal(Transaction.Type.INCOME)
            .subtract(
                getTotal(Transaction.Type.EXPENSE)
            );
    }

    public String getStorageLocation() {
        return storage.getFileLocation();
    }
}