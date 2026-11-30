package com.alangmanja.model;

/** Model class (maps to a table in database/schema.sql). */
public class Activity {

    private int id;
    private String name;
    private String description;
    private double price;
    private boolean free;

    public Activity() {
    }

    public Activity(int id, String name, String description, double price, boolean free) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.free = free;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isFree() {
        return free;
    }

    public void setFree(boolean free) {
        this.free = free;
    }
}
