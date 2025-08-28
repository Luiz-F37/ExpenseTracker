package br.cesul.expensetracker.model;

import org.bson.types.ObjectId;

import java.time.LocalDate;

public class Expense {
    // Pojo simples que representa uma
    // Id
    // description
    // amount
    // date

    private ObjectId id; //--> Pq é Id e não String? pq esse ID e gerado no mongo
    private String description;
    private double amount;
    private LocalDate date;

    public Expense(){}

    public Expense(LocalDate date, double amount, String description) {
        this.date = date;
        this.amount = amount;
        this.description = description;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }
}
