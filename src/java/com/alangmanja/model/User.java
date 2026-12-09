package com.alangmanja.model;

public class User {
    private int id;
    private String name;
    private String ic;
    private String phone;
    private String email;
    private String role;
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
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return "admin".equals(role); }
}
