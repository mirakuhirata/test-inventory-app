package com.example.inventory_app.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class SaleDao {

    private final JdbcTemplate jdbc;

    public SaleDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** product_id が存在するか */
    public boolean existsProductId(int productId) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM product WHERE product_id = ?",
                Integer.class, productId
        );
        return cnt != null && cnt > 0;
    }

    /** 売上をバルク挿入（Spring 6+: int[][] を返す） */
    public int[][] insertBatch(List<Row> rows) {
        final String sql =
                "INSERT INTO sale (product_id, sale_quantity, sale_at) VALUES (?, ?, ?)";

        // ★ジェネリクス <Row> は要りません（型推論でOK）
        return jdbc.batchUpdate(
                sql,
                rows,
                1000,
                (ps, r) -> {
                    ps.setInt(1, r.productId());
                    ps.setInt(2, r.quantity());
                    ps.setTimestamp(3, Timestamp.valueOf(r.saleAt()));
                }
        );
    }

    /** 1行分DTO */
    public record Row(int productId, int quantity, LocalDateTime saleAt) {}
}
