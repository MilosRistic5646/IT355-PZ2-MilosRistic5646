package com.renault.car;

import com.renault.ad.Ad;
import com.renault.ad.AdRepository;
import com.renault.files.ImageResolver;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarRepository carRepository;
    private final AdRepository adRepository;
    private final ImageResolver imageResolver;

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(value="page", defaultValue="1") int page,
                                  @RequestParam(value="limit", defaultValue="6") int limit,
                                  @RequestParam(value="sort", defaultValue="-createdAt") String sort) {

        Sort s = sort.startsWith("-") ? Sort.by(sort.substring(1)).descending() : Sort.by(sort).ascending();
        Pageable pb = PageRequest.of(Math.max(0, page-1), Math.max(1, limit), s);
        var p = carRepository.findAll(pb);

        var items = p.getContent();
        for (var c : items) {
            if (c.getImages() == null || c.getImages().isEmpty()) {
                String url = imageResolver.resolveModelImage(c.getBrand(), c.getModel());
                if (url != null) {
                    c.setImages(List.of(url));
                }
            }
        }

        Map<String,Object> resp = new HashMap<>();
        resp.put("total", p.getTotalElements());
        resp.put("page", page);
        resp.put("pages", p.getTotalPages());
        resp.put("items", items);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        var car = carRepository.findById(id).orElse(null);
        if (car == null) return ResponseEntity.status(404).body(Map.of("error","Car not found"));
        if (car.getImages() == null || car.getImages().isEmpty()) {
            String url = imageResolver.resolveModelImage(car.getBrand(), car.getModel());
            if (url != null) car.setImages(List.of(url));
        }
        return ResponseEntity.ok(car);
    }

    // SAMO ADMIN kreira vozilo (user/guest ne)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody CreateCarReq req,
                                    @RequestHeader(value="X-Requested-With", required=false) String xreq,
                                    @RequestHeader(value="Authorization", required=false) String auth) {

        if (req.price == null) return ResponseEntity.badRequest().body(Map.of("error","price is required"));
        var car = Car.builder()
                .brand(trim(req.brand))
                .model(trim(req.model))
                .year(req.year)
                .fuelType(trim(req.fuelType))
                .transmission(trim(req.transmission))
                .mileage(req.mileage)
                .features(req.features)
                .description(trim(req.description))
                .images(req.images)
                .price(req.price)
                .build();
        car = carRepository.save(car);

        Ad ad = null;
        if (Boolean.TRUE.equals(req.createAd)) {
            String title = (req.title != null && !req.title.isBlank())
                    ? req.title.trim()
                    : ((car.getBrand() != null ? car.getBrand() : "") + " " + (car.getModel() != null ? car.getModel() : "")).trim();
            ad = adRepository.save(Ad.builder()
                    .title(title)
                    .carId(car.getId())
                    .seller("Admin")
                    .price(car.getPrice())
                    .status("active")
                    .build());
        }
        return ResponseEntity.status(201).body(Map.of("car", car, "adId", ad != null ? ad.getId() : null));
    }

    private String trim(String s) { return s == null ? null : s.trim(); }

    @Data
    static class CreateCarReq {
        public String brand; public String model; public Integer year;
        public String fuelType; public String transmission; public Integer mileage;
        public List<String> features; public String description; public List<String> images;
        public Integer price;
        // ad options
        public Boolean createAd; public String title;
    }
}
