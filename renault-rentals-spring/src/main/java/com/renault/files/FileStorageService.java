package com.renault.files;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadsDir;

    public FileStorageService(@Value("${app.uploads-dir}") String uploadsDir) throws IOException {
        this.uploadsDir = Path.of(uploadsDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadsDir);
    }

    public String storeImage(MultipartFile file) throws IOException {
        String ext = ".jpg";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String name = System.currentTimeMillis() + "-" + UUID.randomUUID() + ext;
        Path dest = uploadsDir.resolve(name);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        return name;
    }
}
