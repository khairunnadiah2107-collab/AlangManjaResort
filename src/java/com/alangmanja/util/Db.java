package com.alangmanja.util;

import java.sql.*;
import java.util.*;

/** Java DB (Derby) connection + tiny JDBC helpers. Change URL/USER/PASS here only. */
public class Db {
    private static final String URL = "jdbc:derby://localhost:1527/alangmanja", USER = "app", PASS = "app";

    public interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private static volatile boolean schemaReady = false;

    public static Connection get() throws SQLException {
        try { Class.forName("org.apache.derby.jdbc.ClientDriver"); }
        catch (ClassNotFoundException e) { throw new SQLException("Add the Java DB Driver library", e); }
        Connection c = DriverManager.getConnection(URL, USER, PASS);
        if (!schemaReady) upgradeSchema(c);
        return c;
    }

    /** Called once from the other DAO classes that need the newer columns (kept for older code). */
    public static void ensureSchema() throws SQLException { get().close(); }

    /**
     * Older databases are upgraded here, once, the first time the app connects, so nobody has to run extra SQL:
     *  - accommodations.available  (staff can switch an accommodation off)
     *  - bookings.paid_amount      (how much of the booking total staff have already verified as paid;
     *                               the BBQ price is added to the total, so the rest is a balance to pay)
     */
    private static synchronized void upgradeSchema(Connection c) throws SQLException {
        if (schemaReady) return;
        DatabaseMetaData md = c.getMetaData();
        if (hasTable(md, "ACCOMMODATIONS") && !hasColumn(md, "ACCOMMODATIONS", "AVAILABLE"))
            run(c, "ALTER TABLE accommodations ADD COLUMN available BOOLEAN NOT NULL DEFAULT TRUE");
        if (hasTable(md, "BOOKINGS") && !hasColumn(md, "BOOKINGS", "PAID_AMOUNT")) {
            run(c, "ALTER TABLE bookings ADD COLUMN paid_amount DOUBLE NOT NULL DEFAULT 0");
            run(c, "UPDATE bookings SET paid_amount=total WHERE payment_status='paid'");   // reservations paid before this upgrade
        }
        if (hasTable(md, "BOOKINGS") && !hasColumn(md, "BOOKINGS", "DISCOUNT"))
            run(c, "ALTER TABLE bookings ADD COLUMN discount INT NOT NULL DEFAULT 0");
        schemaReady = hasTable(md, "ACCOMMODATIONS") && hasTable(md, "BOOKINGS");
    }

    private static boolean hasTable(DatabaseMetaData md, String t) throws SQLException {
        try (ResultSet rs = md.getTables(null, null, t, null)) { return rs.next(); }
    }
    private static boolean hasColumn(DatabaseMetaData md, String t, String col) throws SQLException {
        try (ResultSet rs = md.getColumns(null, null, t, col)) { return rs.next(); }
    }
    private static void run(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement()) { st.executeUpdate(sql); }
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
