package com.alangmanja.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.sql.*;
import java.util.*;

/** PostgreSQL (Neon) connection + tiny JDBC helpers. The address comes from the DATABASE_URL environment variable. */
public class Db {
    public interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private static volatile boolean schemaReady = false;

    public static Connection get() throws SQLException {
        try { Class.forName("org.postgresql.Driver"); }
        catch (ClassNotFoundException e) { throw new SQLException("The PostgreSQL driver is missing", e); }
        String url = System.getenv("DATABASE_URL");
        if (url == null || url.trim().isEmpty()) throw new SQLException("The DATABASE_URL environment variable is not set");
        // postgresql://user:password@host/database?sslmode=require
        URI u;
        try { u = new URI(url.trim()); }
        catch (URISyntaxException e) { throw new SQLException("DATABASE_URL is not a valid connection string"); }
        if (u.getHost() == null || u.getRawUserInfo() == null)
            throw new SQLException("DATABASE_URL must look like postgresql://user:password@host/database");
        String[] login = u.getRawUserInfo().split(":", 2);
        Properties p = new Properties();
        p.setProperty("user", decode(login[0]));
        p.setProperty("password", login.length > 1 ? decode(login[1]) : "");
        p.setProperty("sslmode", u.getQuery() != null && u.getQuery().contains("sslmode=disable") ? "disable" : "require");
        String port = u.getPort() < 0 ? "" : ":" + u.getPort();
        Connection c = DriverManager.getConnection("jdbc:postgresql://" + u.getHost() + port + u.getPath(), p);
        if (!schemaReady) createSchema(c);
        return c;
    }

    private static String decode(String s) throws SQLException {
        try { return URLDecoder.decode(s.replace("+", "%2B"), "UTF-8"); }
        catch (java.io.UnsupportedEncodingException e) { throw new SQLException(e); }
    }

    /** Called once from the other DAO classes that need the newer columns (kept for older code). */
    public static void ensureSchema() throws SQLException { get().close(); }

    /** Creates the tables and starting data the first time the app connects to an empty database. */
    private static synchronized void createSchema(Connection c) throws SQLException {
        if (schemaReady) return;
        try (ResultSet rs = c.getMetaData().getTables(null, "public", "users", null)) {
            if (rs.next()) { schemaReady = true; return; }
        }
        StringBuilder script = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Db.class.getResourceAsStream("/schema-postgres.sql"), "UTF-8"))) {
            for (String line; (line = in.readLine()) != null; ) script.append(line.replaceAll("--.*$", "")).append('\n');
        } catch (java.io.IOException e) { throw new SQLException("Could not read schema-postgres.sql", e); }
        // all or nothing, so a failure does not leave half the tables behind
        c.setAutoCommit(false);
        try (Statement st = c.createStatement()) {
            for (String sql : script.toString().split(";")) if (!sql.trim().isEmpty()) st.executeUpdate(sql);
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
        schemaReady = true;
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

    /** Runs a statement without asking for a generated id. */
    public static void run(String sql, Object... p) throws SQLException {
        try (Connection c = get(); PreparedStatement ps = prep(c, sql, p, false)) { ps.executeUpdate(); }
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
