package com.example.inventory_app.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/** 売上一括取り込みサービスのI/F（DTOは別クラスに分離） */
public interface SalesImportService {
    SalesImportResult importSync(MultipartFile file);
    long enqueue(MultipartFile file);                 // 非同期キュー投入 → ID返す
    Map<String, Object> getStatus(long id);           // {status, errors}
    String getErrorCsv(long id);                      // エラーCSVの中身
}
