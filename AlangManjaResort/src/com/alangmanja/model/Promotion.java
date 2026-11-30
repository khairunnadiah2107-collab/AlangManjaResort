package com.alangmanja.model;

import java.time.LocalDate;

/** Model class (maps to a table in database/schema.sql). */
public class Promotion {

    private int id;
    private String title;
    private String description;
    private int discountPercent;
    private LocalDate validUntil;
    private boolean active;

    public Promotion() {
    }

    public Promotion(int id, String title, String description, int discountPercent, LocalDate validUntil, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.discountPercent = discountPercent;
        this.validUntil = validUntil;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
