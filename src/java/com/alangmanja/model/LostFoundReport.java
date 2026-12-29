package com.alangmanja.model;

public class LostFoundReport {
    private int id;
    private String itemName;
    private String description;
    private String location;
    private String status;
    private java.sql.Date dateLost;
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public java.sql.Date getDateLost() { return dateLost; }
    public void setDateLost(java.sql.Date dateLost) { this.dateLost = dateLost; }

    private String reporterName;
    private String reporterPhone;
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public String getReporterPhone() { return reporterPhone; }
    public void setReporterPhone(String reporterPhone) { this.reporterPhone = reporterPhone; }
}
