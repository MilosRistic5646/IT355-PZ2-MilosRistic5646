package com.renault.booking;

import com.renault.car.CarRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;

    // USER/ADMIN: kreira rezervaciju (guest ne)
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> create(@RequestBody CreateBookingReq req) {
        if (req.carId == null || req.scheduledAt == null) {
            return ResponseEntity.badRequest().body(Map.of("error","Missing fields"));
        }
        var car = carRepository.findById(req.carId).orElse(null);
        if (car == null) return ResponseEntity.badRequest().body(Map.of("error","Invalid carId"));

        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String userId = (auth != null) ? auth.getName() : null;

        var b = Booking.builder()
                .carId(req.carId)
                .userId(userId)
                .scheduledAt(Instant.parse(req.scheduledAt))
                .status("pending")
                .note(req.note)
                .build();
        b = bookingRepository.save(b);
        return ResponseEntity.status(201).body(b);
    }

    @Data
    static class CreateBookingReq { public String carId; public String scheduledAt; public String note; }
}
