package com.example.employee.media.service;

import com.example.employee.media.exception.NotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/** Saves uploaded files in a local folder under random names. */
@Component
public class FileStorage {

    private final Path root;

    public FileStorage(@Value("${media.upload-dir:uploads}") String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    public String save(MultipartFile file) {
        // The client's file name is never used as a path, which prevents path traversal.
        String storedName = UUID.randomUUID().toString();
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(root);
            Files.copy(in, root.resolve(storedName));
            return storedName;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store file", e);
        }
    }

    public Resource load(String storedName) {
        Path path = root.resolve(storedName);
        if (!Files.isRegularFile(path)) {
            throw new NotFoundException("File not found");
        }
        return new FileSystemResource(path);
    }

    public void delete(String storedName) {
        try {
            Files.deleteIfExists(root.resolve(storedName));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete file", e);
        }
    }
}
