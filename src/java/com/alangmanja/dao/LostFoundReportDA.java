package com.alangmanja.dao;
import java.sql.Time;
import com.alangmanja.model.*;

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

    /** Every lost and found report with the guest who made it (staff page). */
    public List<LostFoundReport> findAllLostFound() throws SQLException {
        return Db.list("SELECT l.*, u.name AS reporter_name, u.phone AS reporter_phone FROM lost_found l JOIN users u ON u.id=l.user_id ORDER BY l.id DESC", rs -> {
            LostFoundReport i = new LostFoundReport();
            i.setId(rs.getInt("id")); i.setItemName(rs.getString("item_name")); i.setDescription(rs.getString("description"));
            i.setDateLost(rs.getDate("date_lost")); i.setLocation(rs.getString("location")); i.setStatus(rs.getString("status"));
            i.setReporterName(rs.getString("reporter_name")); i.setReporterPhone(rs.getString("reporter_phone"));
            return i;
        });
    }

    public int updateLostFoundStatus(int id, String status) throws SQLException {
        return Db.update("UPDATE lost_found SET status=? WHERE id=?", status, id);
    }
}
