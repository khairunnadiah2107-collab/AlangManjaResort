package com.alangmanja.model;

import com.alangmanja.data.DataStore;

/** Domain class: the customer who makes a reservation (built from the logged-in User). */
public class Customer {

    private final int customerId;
    private final String customerName;
    private final String icNumber;
    private final String phoneNumber;

    public Customer(User user) {
        this.customerId = user.getId();
        this.customerName = user.getName();
        this.icNumber = user.getIcNumber();
        this.phoneNumber = user.getPhone();
    }

    /** Gets the customer's details (name, IC number, phone number) for the given customer ID. */
    public static Customer getCustomerDetails(int customerId) {
        User user = DataStore.get().findUserById(customerId);
        if (user == null) {
            throw new IllegalArgumentException("Customer not found.");
        }
        return new Customer(user);
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getIcNumber() {
        return icNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
