package com.example.inventory_app.service.storage;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class LocalFileStorage {

    private Path baseDir() throws IOException {
        Path dir = Path.of(System.getProperty("java.io.tmpdir"), "inventory-app-uploads");
        if (!Files.exists(dir)) Files.createDirectories(dir);
        return dir;
    }

    public void saveUpload(long id, byte[] data) throws IOException {
        Files.write(baseDir().resolve("upload_" + id + ".csv"), data);
    }

    public String readErrors(long id) throws IOException {
        Path p = baseDir().resolve("errors_" + id + ".csv");
        if (!Files.exists(p)) return null;
        return Files.readString(p, StandardCharsets.UTF_8);
    }

    public void saveErrors(long id, String csv) throws IOException {
        Files.writeString(baseDir().resolve("errors_" + id + ".csv"), csv, StandardCharsets.UTF_8);
    }
}
