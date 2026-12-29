package com.alangmanja.model;

public class Accommodation {
    private int id;
    private int capacity;
    private String type;
    private String name;
    private String description;
    private double price;
    private boolean available = true;
    private int minCapacity = 1;
    private String facilities;
    private String pricingType = "NIGHTLY";   // NIGHTLY or DAILY
    private String image;
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public int getMinCapacity() { return minCapacity; }
    public void setMinCapacity(int minCapacity) { this.minCapacity = minCapacity; }
    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }
    public String getPricingType() { return pricingType; }
    public void setPricingType(String pricingType) { this.pricingType = pricingType; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    /** True for day-use facilities (priced per day), false for overnight stays. */
    public boolean isDaily() { return "DAILY".equals(pricingType); }
    public String getUnit() { return isDaily() ? "day" : "night"; }
    /** "2-4" when there is a recommended minimum, otherwise just the maximum. */
    public String getCapacityLabel() {
        return minCapacity > 1 && minCapacity < capacity ? minCapacity + "-" + capacity : String.valueOf(capacity);
    }
}
