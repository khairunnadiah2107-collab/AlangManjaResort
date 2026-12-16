package com.alangmanja.dao;

import com.alangmanja.model.LostFoundReport;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/** Database access for lost and found reports (table "lost_found"). */
public class LostFoundReportDA {
    public void create(int customerId, String item, String desc, Date date, String where) throws SQLException {
        Db.update("INSERT INTO lost_found(user_id,item_name,description,date_lost,location) VALUES(?,?,?,?,?)", customerId, item, desc, date, where);
    }

    public List<LostFoundReport> findByCustomer(int customerId) throws SQLException {
        return Db.list("SELECT * FROM lost_found WHERE user_id=? ORDER BY id DESC", rs -> {
            LostFoundReport i = new LostFoundReport();
            i.setId(rs.getInt("id")); i.setItemName(rs.getString("item_name")); i.setDescription(rs.getString("description"));
            i.setDateLost(rs.getDate("date_lost")); i.setLocation(rs.getString("location")); i.setStatus(rs.getString("status"));
            return i;
        }, customerId);
    }
}
