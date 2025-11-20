package com.example.inventory_app.service;

import java.util.ArrayList;
import java.util.List;

/** 同期取込の結果DTO（非同期用の進捗は別管理） */
public class SalesImportResult {
    /** 登録できた件数の合計 */
    public int inserted = 0;
    /** 行エラー一覧 */
    public List<RowError> errors = new ArrayList<>();

    /** エラーが1件でもあれば true */
    public boolean hasErrors() { return errors != null && !errors.isEmpty(); }

    /** 1行ぶんのエラー情報 */
    public static class RowError {
        public final int row;      // 行番号（1始まりの想定）
        public final String reason;
        public RowError(int row, String reason) { this.row = row; this.reason = reason; }
    }
}
