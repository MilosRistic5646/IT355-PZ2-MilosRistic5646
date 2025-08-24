package com.renault.files;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileStorageService storageService;

    @PostMapping("/image")
    public ResponseEntity<?> uploadImage(@RequestParam("image") MultipartFile image, HttpServletRequest req) throws IOException {
        if (image == null || image.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error","No file uploaded"));
        String filename = storageService.storeImage(image);
        String host = req.getServerName();
        int port = req.getServerPort();
        String url = "http://" + host + ":" + port + "/uploads/" + filename;
        return ResponseEntity.status(201).body(Map.of("url", url, "filename", filename));
    }
}
