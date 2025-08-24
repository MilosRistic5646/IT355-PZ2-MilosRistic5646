package com.renault.carousel;

import com.renault.files.ImageResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CarouselController {

    private final ImageResolver imageResolver;

    @GetMapping("/carousel")
    public ResponseEntity<?> carousel() {
        return ResponseEntity.ok(Map.of("images", imageResolver.resolveCarousel()));
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
