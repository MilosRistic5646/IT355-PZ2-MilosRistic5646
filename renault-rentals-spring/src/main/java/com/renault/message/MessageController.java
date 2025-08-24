package com.renault.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final Path dataPath = Path.of("./data").toAbsolutePath().normalize();
    private final Path filePath = dataPath.resolve("messages.ndjson");
    private final ObjectMapper om = new ObjectMapper();

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateMessageReq req) throws IOException {
        Files.createDirectories(dataPath);

        Map<String, Object> entry = new HashMap<>();
        entry.put("at", Instant.now().toString());
        entry.put("name", req.name);
        entry.put("email", req.email);
        entry.put("phone", req.phone);
        entry.put("subject", req.subject);
        entry.put("message", req.message);

        // NDJSON = jedan JSON po liniji
        String line = om.writeValueAsString(entry) + "\n";

        // Ako očekuješ paralelizam, možeš dodati synchronized blok oko writeString
        Files.writeString(
                filePath,
                line,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );

        return ResponseEntity.status(201).body(Map.of("ok", true));
    }

    @Data
    static class CreateMessageReq {
        @NotBlank public String name;
        @Email public String email;
        public String phone;
        public String subject;
        @NotBlank public String message;
        public String date; // ako ti treba, dodaj u entry
    }
}
