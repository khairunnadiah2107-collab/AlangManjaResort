package com.alangmanja.dao;

import com.alangmanja.model.Promotion;
import com.alangmanja.util.Db;
import java.sql.SQLException;
import java.util.List;

public class PromotionDAO {
    /** Active promotions that have not expired. */
    public List<Promotion> findActive() throws SQLException {
        return Db.list("SELECT * FROM promotions WHERE active=TRUE AND (valid_until IS NULL OR valid_until>=CURRENT_DATE) ORDER BY id", rs -> {
            Promotion p = new Promotion();
            p.setId(rs.getInt("id")); p.setTitle(rs.getString("title")); p.setDescription(rs.getString("description"));
            p.setDiscount(rs.getInt("discount")); p.setValidUntil(rs.getDate("valid_until"));
            return p;
        });
    }
}
