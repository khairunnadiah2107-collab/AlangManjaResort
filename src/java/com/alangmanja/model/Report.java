package com.alangmanja.model;

/** Summary numbers shown on the staff dashboard. */
public class Report {
    private int totalReservations;
    private int waitingReservations;
    private int totalCustomers;
    private double revenue;

    public int getTotalReservations() { return totalReservations; }
    public void setTotalReservations(int totalReservations) { this.totalReservations = totalReservations; }
    public int getWaitingReservations() { return waitingReservations; }
    public void setWaitingReservations(int waitingReservations) { this.waitingReservations = waitingReservations; }
    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }
    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}
