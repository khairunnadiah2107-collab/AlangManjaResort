package com.alangmanja.model;

import java.time.LocalDate;

/** Model class (maps to a table in database/schema.sql). */
public class LostFoundItem {

    private int id;
    private int userId;
    private String itemName;
    private String description;
    private LocalDate dateLost;
    private String location;
    private String status;

    public LostFoundItem() {
    }

    public LostFoundItem(int id, int userId, String itemName, String description, LocalDate dateLost, String location, String status) {
        this.id = id;
        this.userId = userId;
        this.itemName = itemName;
        this.description = description;
        this.dateLost = dateLost;
        this.location = location;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateLost() {
        return dateLost;
    }

    public void setDateLost(LocalDate dateLost) {
        this.dateLost = dateLost;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
