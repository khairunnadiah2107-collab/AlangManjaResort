package com.alangmanja.dao;

import com.alangmanja.model.Staff;
import com.alangmanja.util.Db;
import com.alangmanja.util.PasswordUtil;
import java.sql.SQLException;

/**
 * Database access for staff members.
 * Staff share the existing USERS table (ID, NAME, IC, PHONE, EMAIL, PASSWORD, ROLE)
 * and are told apart from customers by ROLE = 'STAFF'.
 */
public class StaffDA {
    public static final String ROLE = "STAFF";

    private static final String COLS = "SELECT id, name, ic, phone, email FROM users WHERE UPPER(role)='STAFF' ";

    private static Staff map(java.sql.ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setId(rs.getInt(1)); s.setName(rs.getString(2)); s.setIc(rs.getString(3));
        s.setPhone(rs.getString(4)); s.setEmail(rs.getString(5));
        return s;
    }

    /** Login with Email + Password. Returns null when they do not match a registered staff account. */
    public Staff login(String email, String password) throws SQLException {
        return Db.one(COLS + "AND email=? AND password=?", StaffDA::map,
                email.trim().toLowerCase(), PasswordUtil.hash(password));
    }

    public Staff findById(int id) throws SQLException {
        return Db.one(COLS + "AND id=?", StaffDA::map, id);
    }

    /** EMAIL is unique across the whole USERS table, so every role is checked. */
    public boolean emailTaken(String email) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM users WHERE email=?", email.trim().toLowerCase()) > 0;
    }

    /** Registers a new staff account (ROLE = 'STAFF'). The password is hashed before it is saved. */
    public void create(String name, String ic, String phone, String email, String password) throws SQLException {
        Db.update("INSERT INTO users(name,ic,phone,email,password,role) VALUES(?,?,?,?,?,?)",
                name.trim(), ic.trim(), phone.trim(), email.trim().toLowerCase(), PasswordUtil.hash(password), ROLE);
    }
    /** True only when no staff account exists yet. */
    public boolean isNoStaff() throws SQLException {
     return Db.count("SELECT COUNT(*) FROM users WHERE UPPER(role)='STAFF'") == 0;
    }
}