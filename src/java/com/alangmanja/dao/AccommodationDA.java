package com.alangmanja.dao;
import java.sql.ResultSet;

import com.alangmanja.model.Accommodation;
import com.alangmanja.util.Db;
import java.sql.SQLException;
import java.util.List;

public class AccommodationDA {
    private static Accommodation map(java.sql.ResultSet rs) throws SQLException {
        Accommodation a = new Accommodation();
        a.setId(rs.getInt("id")); a.setType(rs.getString("type")); a.setName(rs.getString("name"));
        a.setDescription(rs.getString("description")); a.setPrice(rs.getDouble("price")); a.setCapacity(rs.getInt("capacity"));
        a.setAvailable(rs.getBoolean("available"));
        a.setMinCapacity(rs.getInt("min_capacity")); a.setFacilities(rs.getString("facilities"));
        a.setPricingType(rs.getString("pricing_type")); a.setImage(rs.getString("image"));
        return a;
    }
    /** Only the accommodations staff have left switched on (customers cannot see or book the others). */
    public List<Accommodation> findAll() throws SQLException { return Db.list("SELECT * FROM accommodations WHERE available=TRUE ORDER BY id", AccommodationDA::map); }
    public Accommodation findById(int id) throws SQLException { return Db.one("SELECT * FROM accommodations WHERE id=?", AccommodationDA::map, id); }

    /** Every accommodation, including the ones switched off (staff pages). */
    public List<Accommodation> findAllForStaff() throws SQLException {
        return Db.list("SELECT * FROM accommodations WHERE type<>'BBQ' ORDER BY id", AccommodationDA::map);
    }

    public void create(Accommodation a) throws SQLException {
        Db.update("INSERT INTO accommodations(type,name,description,price,capacity,available,min_capacity,facilities,pricing_type,image) VALUES(?,?,?,?,?,?,?,?,?,?)",
                a.getType(), a.getName(), a.getDescription(), a.getPrice(), a.getCapacity(), a.isAvailable(),
                a.getMinCapacity(), a.getFacilities(), a.getPricingType(), a.getImage());
    }

    public void update(Accommodation a) throws SQLException {
        Db.update("UPDATE accommodations SET type=?, name=?, description=?, price=?, capacity=?, available=?, min_capacity=?, facilities=?, pricing_type=?, image=? WHERE id=?",
                a.getType(), a.getName(), a.getDescription(), a.getPrice(), a.getCapacity(), a.isAvailable(),
                a.getMinCapacity(), a.getFacilities(), a.getPricingType(), a.getImage(), a.getId());
    }

    public void setAvailable(int id, boolean available) throws SQLException {
        Db.update("UPDATE accommodations SET available=? WHERE id=?", available, id);
    }
}
