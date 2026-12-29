package com.alangmanja.model;

/** A resort staff member. Saved in the "USERS" table with ROLE = 'STAFF'. The password is never kept here. */
public class Staff {
    private int id;
    private String name;
    private String ic;
    private String phone;
    private String email;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIc() { return ic; }
    public void setIc(String ic) { this.ic = ic; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /** The JSP pages use ${sessionScope.user.staff} to decide which menu to show. */
    public boolean isStaff() { return true; }
}