package com.smartexpense.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Transaction {

    public enum Type {
        INCOME,
        EXPENSE
    }

    private final String id;
    private final LocalDate date;
    private final Type type;
    private final String category;
    private final String description;
    private final BigDecimal amount;

    public Transaction(LocalDate date, Type type, String category,
                       String description, BigDecimal amount) {

        this(
            UUID.randomUUID().toString(),
            date,
            type,
            category,
            description,
            amount
        );
    }

    public Transaction(String id, LocalDate date, Type type,
                       String category, String description,
                       BigDecimal amount) {

        if (date == null || type == null || amount == null
                || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Date, type and positive amount are required."
            );
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                "Category is required."
            );
        }

        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category.trim();
        this.description = description == null
                ? "" : description.trim();
        this.amount = amount;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public Type getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}