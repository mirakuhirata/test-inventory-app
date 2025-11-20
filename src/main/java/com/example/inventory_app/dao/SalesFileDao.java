package com.example.inventory_app.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Repository
public class SalesFileDao {
    private final JdbcTemplate jdbc;

    public SalesFileDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long createWaiting(String fileName, LocalDateTime uploadedAt) {
        String sql = "INSERT INTO SalesFile (file_name, status, uploaded_at) VALUES (?, 'waiting', ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, fileName);
            ps.setTimestamp(2, Timestamp.valueOf(uploadedAt));
            return ps;
        }, kh);
        Number key = kh.getKey();
        return key == null ? -1L : key.longValue();
    }

    public void updateStatus(long id, String status) {
        jdbc.update("UPDATE SalesFile SET status = ? WHERE salesFile_id = ?", status, id);
    }

    public String getStatus(long id) {
        return jdbc.query("SELECT status FROM SalesFile WHERE salesFile_id = ?",
                rs -> rs.next() ? rs.getString(1) : "notfound", id);
    }
}
