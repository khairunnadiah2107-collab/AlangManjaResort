package com.alangmanja.util;

import java.sql.*;
import java.util.*;

/** Java DB (Derby) connection + tiny JDBC helpers. Change URL/USER/PASS here only. */
public class Db {
    private static final String URL = "jdbc:derby://localhost:1527/alangmanja", USER = "app", PASS = "app";

    public interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    public static Connection get() throws SQLException {
        try { Class.forName("org.apache.derby.jdbc.ClientDriver"); }
        catch (ClassNotFoundException e) { throw new SQLException("Add the Java DB Driver library", e); }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static PreparedStatement prep(Connection c, String sql, Object[] p, boolean keys) throws SQLException {
        PreparedStatement ps = keys ? c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) : c.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
        return ps;
    }

    public static <T> List<T> list(String sql, Mapper<T> m, Object... p) throws SQLException {
        List<T> out = new ArrayList<>();
        try (Connection c = get(); PreparedStatement ps = prep(c, sql, p, false); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(m.map(rs));
        }
        return out;
    }

    public static <T> T one(String sql, Mapper<T> m, Object... p) throws SQLException {
        List<T> l = list(sql, m, p);
        return l.isEmpty() ? null : l.get(0);
    }

    public static int count(String sql, Object... p) throws SQLException {
        Integer n = one(sql, rs -> rs.getInt(1), p);
        return n == null ? 0 : n;
    }

    public static double sum(String sql, Object... p) throws SQLException {
        Double n = one(sql, rs -> rs.getDouble(1), p);
        return n == null ? 0 : n;
    }

    /** Runs INSERT/UPDATE/DELETE. Returns the generated id for an INSERT, else the row count. */
    public static int update(String sql, Object... p) throws SQLException {
        boolean insert = sql.trim().regionMatches(true, 0, "INSERT", 0, 6);
        try (Connection c = get(); PreparedStatement ps = prep(c, sql, p, insert)) {
            int n = ps.executeUpdate();
            if (insert) try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) return k.getInt(1); }
            return n;
        }
    }
}
