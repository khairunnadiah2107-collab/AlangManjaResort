package com.alangmanja.dao;

import com.alangmanja.model.Accommodation;
import com.alangmanja.util.Db;
import java.sql.SQLException;
import java.util.List;

public class AccommodationDAO {
    private static Accommodation map(java.sql.ResultSet rs) throws SQLException {
        Accommodation a = new Accommodation();
        a.setId(rs.getInt("id")); a.setType(rs.getString("type")); a.setName(rs.getString("name"));
        a.setDescription(rs.getString("description")); a.setPrice(rs.getDouble("price")); a.setCapacity(rs.getInt("capacity"));
        return a;
    }
    public List<Accommodation> findAll() throws SQLException { return Db.list("SELECT * FROM accommodations ORDER BY id", AccommodationDAO::map); }
    public Accommodation findById(int id) throws SQLException { return Db.one("SELECT * FROM accommodations WHERE id=?", AccommodationDAO::map, id); }
}
