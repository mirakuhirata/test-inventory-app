package com.example.inventory_app.service;

import com.example.inventory_app.dao.SaleDao;
import com.example.inventory_app.dao.SaleDao.Row;
import com.example.inventory_app.dao.SalesFileDao;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SalesImportServiceJdbcImpl implements SalesImportService {

    private final SaleDao saleDao;
    private final SalesFileDao salesFileDao;   // ★追加

    // ★コンストラクタに SalesFileDao を追加
    public SalesImportServiceJdbcImpl(SaleDao saleDao, SalesFileDao salesFileDao) {
        this.saleDao = saleDao;
        this.salesFileDao = salesFileDao;
    }

    /** 同期取り込み：CSVを読み、検証し、まとめてINSERT */
    @Override
    public SalesImportResult importSync(MultipartFile file) {
        SalesImportResult result = new SalesImportResult();
        List<Row> rows = new ArrayList<>();

        // ① まず salesfile に履歴を waiting で1行登録
        String originalName = file.getOriginalFilename();
        String fileName = (originalName != null && !originalName.isBlank())
                ? originalName
                : "(no name)";

        long salesFileId = salesFileDao.createWaiting(fileName, LocalDateTime.now());

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNo = 0;

            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;

                String[] c = line.split(",", -1);
                if (c.length < 3) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "列数不足（3列必要）"));
                    continue;
                }

                // 1: product_id
                Integer productId = parseIntSafe(c[0]);
                if (productId == null) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "product_idが整数ではありません: " + c[0]));
                    continue;
                }
                if (!saleDao.existsProductId(productId.intValue())) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "存在しない product_id: " + productId));
                    continue;
                }

                // 2: quantity
                Integer qty = parseIntSafe(c[1]);
                if (qty == null) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "quantityが整数ではありません: " + c[1]));
                    continue;
                }
                if (qty < 1) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "quantityは1以上が必要"));
                    continue;
                }

                // 3: sale_at (例: 2025-11-10T10:30:00)
                LocalDateTime at;
                try {
                    at = LocalDateTime.parse(c[2].trim());
                } catch (DateTimeParseException e) {
                    result.errors.add(new SalesImportResult.RowError(lineNo, "sale_atの日時形式が不正です（例: 2025-11-10T10:30:00）"));
                    continue;
                }

                rows.add(new Row(productId, qty, at));
            }
        } catch (Exception ex) {
            // ファイル読み込み時の想定外エラー
            result.errors.add(new SalesImportResult.RowError(0, "ファイル読み込みエラー: " + ex.getMessage()));
        }

        // CSV自体が空（かつ他エラーなし）
        if (rows.isEmpty() && !result.hasErrors()) {
            result.errors.add(new SalesImportResult.RowError(0, "CSVが空です"));
        }

        // ② ここでエラーがあれば sale には登録せず、salesfile を error にして終了
        if (result.hasErrors()) {
            if (salesFileId > 0) {
                salesFileDao.updateStatus(salesFileId, "error");
            }
            return result;
        }

        // ③ まとめてINSERT（Spring 6系: int[][] が返る）
        int[][] counts = saleDao.insertBatch(rows);

        int sum = 0;
        for (int[] batch : counts) {
            for (int c : batch) sum += c;
        }
        result.inserted = sum;

        // ④ 正常終了したので salesfile のステータスを done に更新
        if (salesFileId > 0) {
            salesFileDao.updateStatus(salesFileId, "done");
        }

        return result;
    }

    @Override
    public long enqueue(MultipartFile file) {
        // 非同期は今回は未実装（ダミーのままでもOK）
        return 1L;
    }

    @Override
    public Map<String, Object> getStatus(long id) {
        // 必要なら salesFile の status を返すようにしても良い
        String status = salesFileDao.getStatus(id);
        return Map.of("status", status, "errors", 0);
    }

    @Override
    public String getErrorCsv(long id) {
        return null; // 未実装
    }

    // ----------------- helpers -----------------
    private static Integer parseIntSafe(String s) {
        try {
            return Integer.valueOf(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
