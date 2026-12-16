package com.alangmanja.dao;

import com.alangmanja.model.Promotion;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class PromotionDAO {
    private static Promotion map(java.sql.ResultSet rs) throws SQLException {
        Promotion p = new Promotion();
        p.setId(rs.getInt("id")); p.setTitle(rs.getString("title")); p.setDescription(rs.getString("description"));
        p.setDiscount(rs.getInt("discount")); p.setValidUntil(rs.getDate("valid_until")); p.setActive(rs.getBoolean("active"));
        return p;
    }

    /** Active promotions that have not expired. */
    public List<Promotion> findActive() throws SQLException {
        return Db.list("SELECT * FROM promotions WHERE active=TRUE AND (valid_until IS NULL OR valid_until>=CURRENT_DATE) ORDER BY id", PromotionDAO::map);
    }

    /** Every promotion, active or not (staff page). */
    public List<Promotion> findAll() throws SQLException { return Db.list("SELECT * FROM promotions ORDER BY id DESC", PromotionDAO::map); }
    public Promotion findById(int id) throws SQLException { return Db.one("SELECT * FROM promotions WHERE id=?", PromotionDAO::map, id); }

    public void create(String title, String desc, int discount, Date validUntil, boolean active) throws SQLException {
        Db.update("INSERT INTO promotions(title,description,discount,valid_until,active) VALUES(?,?,?,?,?)", title, desc, discount, validUntil, active);
    }
    public void update(int id, String title, String desc, int discount, Date validUntil, boolean active) throws SQLException {
        Db.update("UPDATE promotions SET title=?, description=?, discount=?, valid_until=?, active=? WHERE id=?", title, desc, discount, validUntil, active, id);
    }
    public void setActive(int id, boolean active) throws SQLException { Db.update("UPDATE promotions SET active=? WHERE id=?", active, id); }
    public void delete(int id) throws SQLException { Db.update("DELETE FROM promotions WHERE id=?", id); }
}
