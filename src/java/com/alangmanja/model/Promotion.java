package com.alangmanja.model;

public class Promotion {
    private int id;
    private int discount;
    private boolean active;
    private String title;
    private String description;
    private java.sql.Date validUntil;
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public java.sql.Date getValidUntil() { return validUntil; }
    public void setValidUntil(java.sql.Date validUntil) { this.validUntil = validUntil; }

}
