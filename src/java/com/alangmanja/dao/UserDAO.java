package com.alangmanja.dao;

import com.alangmanja.model.User;
import com.alangmanja.util.Db;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.List;

public class UserDAO {
    private static final String COLS = "SELECT id, name, ic, phone, email, role FROM users ";

    public static String hash(String s) {
        try {
            StringBuilder sb = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static User map(java.sql.ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt(1)); u.setName(rs.getString(2)); u.setIc(rs.getString(3));
        u.setPhone(rs.getString(4)); u.setEmail(rs.getString(5)); u.setRole(rs.getString(6));
        return u;
    }

    /** Customer login by e-mail (role customer only). */
    public User loginCustomer(String email, String pw) throws SQLException {
        return Db.one(COLS + "WHERE email=? AND password=? AND role='customer'", UserDAO::map, email.trim().toLowerCase(), hash(pw));
    }

    /** Admin login: username is the part before @ (admin), or the full e-mail. */
    public User loginAdmin(String username, String pw) throws SQLException {
        String u = username.trim().toLowerCase();
        return Db.one(COLS + "WHERE role='admin' AND password=? AND (email=? OR email=?)", UserDAO::map, hash(pw), u, u + "@alangmanja.com");
    }

    public User findById(int id) throws SQLException { return Db.one(COLS + "WHERE id=?", UserDAO::map, id); }

    public boolean emailTaken(String email, int exceptId) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM users WHERE email=? AND id<>?", email.trim().toLowerCase(), exceptId) > 0;
    }

    public void create(String name, String ic, String phone, String email, String pw) throws SQLException {
        Db.update("INSERT INTO users(name,ic,phone,email,password,role) VALUES(?,?,?,?,?,'customer')", name.trim(), ic.trim(), phone.trim(), email.trim().toLowerCase(), hash(pw));
    }

    public void updateProfile(int id, String name, String phone, String email) throws SQLException {
        Db.update("UPDATE users SET name=?, phone=?, email=? WHERE id=?", name.trim(), phone.trim(), email.trim().toLowerCase(), id);
    }

    public int count() throws SQLException { return Db.count("SELECT COUNT(*) FROM users"); }
}
