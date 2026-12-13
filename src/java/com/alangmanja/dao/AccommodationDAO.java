package com.alangmanja.dao;

import com.alangmanja.model.Accommodation;
import com.alangmanja.util.Db;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class AccommodationDAO {
    private static boolean schemaReady = false;

    /**
     * Staff can switch an accommodation on or off, which needs an "available" column.
     * Databases created from an older database.sql get the column added here, once, automatically.
     */
    public static synchronized void ensureSchema() throws SQLException {
        if (schemaReady) return;
        try (Connection c = Db.get()) {
            try (ResultSet rs = c.getMetaData().getColumns(null, null, "ACCOMMODATIONS", "AVAILABLE")) {
                if (!rs.next()) {
                    try (Statement st = c.createStatement()) {
                        st.executeUpdate("ALTER TABLE accommodations ADD COLUMN available BOOLEAN NOT NULL DEFAULT TRUE");
                    }
                }
            }
        }
        schemaReady = true;
    }

    private static Accommodation map(ResultSet rs) throws SQLException {
        Accommodation a = new Accommodation();
        a.setId(rs.getInt("id")); a.setType(rs.getString("type")); a.setName(rs.getString("name"));
        a.setDescription(rs.getString("description")); a.setPrice(rs.getDouble("price")); a.setCapacity(rs.getInt("capacity"));
        a.setAvailable(rs.getBoolean("available"));
        return a;
    }

    /** Accommodations customers can book (staff can switch some off). */
    public List<Accommodation> findAll() throws SQLException {
        ensureSchema();
        return Db.list("SELECT * FROM accommodations WHERE available=TRUE ORDER BY id", AccommodationDAO::map);
    }

    /** Every accommodation, including the ones switched off (staff pages). */
    public List<Accommodation> findAllForStaff() throws SQLException {
        ensureSchema();
        return Db.list("SELECT * FROM accommodations ORDER BY id", AccommodationDAO::map);
    }

    public Accommodation findById(int id) throws SQLException {
        ensureSchema();
        return Db.one("SELECT * FROM accommodations WHERE id=?", AccommodationDAO::map, id);
    }

    public void create(String type, String name, String desc, double price, int capacity, boolean available) throws SQLException {
        ensureSchema();
        Db.update("INSERT INTO accommodations(type,name,description,price,capacity,available) VALUES(?,?,?,?,?,?)", type, name, desc, price, capacity, available);
    }

    public void update(int id, String type, String name, String desc, double price, int capacity, boolean available) throws SQLException {
        ensureSchema();
        Db.update("UPDATE accommodations SET type=?, name=?, description=?, price=?, capacity=?, available=? WHERE id=?", type, name, desc, price, capacity, available, id);
    }

    public void setAvailable(int id, boolean available) throws SQLException {
        ensureSchema();
        Db.update("UPDATE accommodations SET available=? WHERE id=?", available, id);
    }
}
