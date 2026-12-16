package com.alangmanja.dao;

import com.alangmanja.model.Customer;
import com.alangmanja.util.Db;
import com.alangmanja.util.PasswordUtil;
import java.sql.SQLException;

/**
 * Database access for customers.
 * Customers share the existing USERS table (ID, NAME, IC, PHONE, EMAIL, PASSWORD, ROLE)
 * and are told apart from staff by ROLE = 'CUSTOMER'.
 * Reads use UPPER(role) so older rows saved as 'customer' still work.
 */
public class CustomerDA {
    public static final String ROLE = "CUSTOMER";

    private static final String COLS = "SELECT id, name, ic, phone, email FROM users WHERE UPPER(role)='CUSTOMER' ";

    private static Customer map(java.sql.ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt(1)); c.setName(rs.getString(2)); c.setIc(rs.getString(3));
        c.setPhone(rs.getString(4)); c.setEmail(rs.getString(5));
        return c;
    }

    /** Login with Email + Password. Returns null when they do not match a registered customer. */
    public Customer login(String email, String password) throws SQLException {
        return Db.one(COLS + "AND email=? AND password=?", CustomerDA::map, email.trim().toLowerCase(), PasswordUtil.hash(password));
    }

    public Customer findById(int id) throws SQLException {
        return Db.one(COLS + "AND id=?", CustomerDA::map, id);
    }

    public boolean emailTaken(String email, int exceptId) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM users WHERE email=? AND id<>?", email.trim().toLowerCase(), exceptId) > 0;
    }

    /** Registers a new customer (ROLE = 'CUSTOMER'). The password is hashed before it is saved. */
    public void create(String name, String ic, String phone, String email, String password) throws SQLException {
        Db.update("INSERT INTO users(name,ic,phone,email,password,role) VALUES(?,?,?,?,?,?)",
                name.trim(), ic.trim(), phone.trim(), email.trim().toLowerCase(), PasswordUtil.hash(password), ROLE);
    }

    public void updateProfile(int id, String name, String phone, String email) throws SQLException {
        Db.update("UPDATE users SET name=?, phone=?, email=? WHERE id=? AND UPPER(role)='CUSTOMER'", name.trim(), phone.trim(), email.trim().toLowerCase(), id);
    }

    public int count() throws SQLException {
        return Db.count("SELECT COUNT(*) FROM users WHERE UPPER(role)='CUSTOMER'");
    }
}