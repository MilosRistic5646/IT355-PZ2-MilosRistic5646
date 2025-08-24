package com.renault.ad;

import com.renault.car.Car;
import com.renault.car.CarRepository;
import com.renault.files.ImageResolver;
import com.renault.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ads")
@RequiredArgsConstructor
public class AdController {

    private final AdRepository adRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final ImageResolver imageResolver;

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(value = "page", defaultValue = "1") int page,
                                  @RequestParam(value = "limit", defaultValue = "6") int limit,
                                  @RequestParam(value = "sort", defaultValue = "-createdAt") String sort,
                                  @RequestParam(value = "status", required = false) String status) {

        Sort s = sort.startsWith("-") ? Sort.by(sort.substring(1)).descending() : Sort.by(sort).ascending();
        Pageable pb = PageRequest.of(Math.max(0, page - 1), Math.max(1, limit), s);

        var p = (status != null && !status.isBlank())
                ? adRepository.findByStatus(status, pb)
                : adRepository.findAll(pb);

        var items = p.getContent().stream().map(this::toDto).toList();

        Map<String, Object> resp = new HashMap<>();
        resp.put("total", p.getTotalElements());
        resp.put("page", page);
        resp.put("pages", p.getTotalPages());
        resp.put("items", items);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        var ad = adRepository.findById(id).orElse(null);
        if (ad == null) return ResponseEntity.status(404).body(Map.of("error", "Ad not found"));
        return ResponseEntity.ok(toDto(ad));
    }

    // USER/ADMIN mogu da rezervišu oglas
    @PostMapping("/{id}/rent")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> rent(@PathVariable String id) {
        var ad = adRepository.findById(id).orElse(null);
        if (ad == null) return ResponseEntity.status(404).body(Map.of("error", "Ad not found"));

        if (!"active".equalsIgnoreCase(ad.getStatus())) {
            return ResponseEntity.status(409).body(Map.of("error", "Ad is not active"));
        }

        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String userId = (auth != null) ? auth.getName() : null;

        ad.setStatus("reserved");
        ad.setRentedBy(userId);
        ad.setRentedAt(Instant.now());
        adRepository.save(ad);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // samo ADMIN može da vrati oglas iz rezervacije u aktivan
    @PostMapping("/{id}/unreserve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> unreserve(@PathVariable String id) {
        var ad = adRepository.findById(id).orElse(null);
        if (ad == null) return ResponseEntity.status(404).body(Map.of("error", "Ad not found"));

        ad.setStatus("active");
        ad.setRentedBy(null);
        ad.setRentedAt(null);
        adRepository.save(ad);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // Brisanje oglasa: samo ADMIN (oba endpointa)
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deletePost(@PathVariable String id,
                                        @RequestParam(value = "cascade", required = false) boolean cascade) {
        return deleteCommon(id, cascade);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteDel(@PathVariable String id,
                                       @RequestParam(value = "cascade", required = false) boolean cascade) {
        return deleteCommon(id, cascade);
    }

    private ResponseEntity<?> deleteCommon(String id, boolean cascade) {
        var ad = adRepository.findById(id).orElse(null);
        if (ad == null) return ResponseEntity.ok(Map.of("ok", true));

        String carId = ad.getCarId();
        adRepository.deleteById(id);

        String deletedCarId = null;
        if (cascade && carId != null) {
            carRepository.deleteById(carId);
            deletedCarId = carId;
        }
        return ResponseEntity.ok(Map.of("ok", true, "deletedCarId", deletedCarId));
    }

    // ---- helpers ----

    private Map<String, Object> toDto(Ad ad) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", ad.getId());
        m.put("_id", ad.getId()); // MERN kompatibilnost
        m.put("title", ad.getTitle());
        m.put("price", ad.getPrice());
        m.put("status", ad.getStatus());
        m.put("rentedBy", ad.getRentedBy());
        m.put("rentedAt", ad.getRentedAt());

        // dopuni car + sliku ako fali
        Car car = carRepository.findById(ad.getCarId()).orElse(null);
        if (car != null && (car.getImages() == null || car.getImages().isEmpty())) {
            String url = imageResolver.resolveModelImage(car.getBrand(), car.getModel());
            if (url != null) car.setImages(List.of(url)); // samo za odgovor (ne upisujemo u bazu)
        }
        m.put("car", car);

        // dopuni rentedByUser da UI može prikazati ime/email
        if (ad.getRentedBy() != null) {
            var u = userRepository.findById(ad.getRentedBy()).orElse(null);
            if (u != null) {
                Map<String,Object> ru = new HashMap<>();
                ru.put("id", u.getId());
                ru.put("_id", u.getId());
                ru.put("name", u.getName());
                ru.put("email", u.getEmail());
                m.put("rentedByUser", ru);
            }
        }

        return m;
    }
}
