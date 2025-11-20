package com.example.inventory_app.controller;

import com.example.inventory_app.service.SalesImportService;
import com.example.inventory_app.service.SalesImportResult;  // ★これを追加
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory/import-sales")
public class SalesImportApiController {

    private final SalesImportService salesImportService;

    public SalesImportApiController(SalesImportService salesImportService) {
        this.salesImportService = salesImportService;
    }

    @PostMapping(params = "mode=sync", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importSync(@RequestPart("file") MultipartFile file) {
        SalesImportResult result = salesImportService.importSync(file);
        return result.hasErrors()
                ? ResponseEntity.badRequest().body(result)
                : ResponseEntity.ok(result);
    }

    @PostMapping(params = "mode=async", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> importAsync(@RequestPart("file") MultipartFile file) {
        long id = salesImportService.enqueue(file);
        return Map.of("id", id);
    }

    @GetMapping("/status/{id}")
    public Map<String, Object> getStatus(@PathVariable long id) {
        return salesImportService.getStatus(id);
    }

    @GetMapping("/error-file/{id}")
    public ResponseEntity<InputStreamResource> downloadErrorCsv(@PathVariable long id) {
        String csv = salesImportService.getErrorCsv(id);
        if (csv == null || csv.isEmpty()) return ResponseEntity.notFound().build();

        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=errors_" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .contentLength(bytes.length)
                .body(new InputStreamResource(new ByteArrayInputStream(bytes)));
    }
}
