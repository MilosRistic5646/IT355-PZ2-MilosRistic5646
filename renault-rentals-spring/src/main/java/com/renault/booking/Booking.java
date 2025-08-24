package com.renault.booking;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("bookings")
public class Booking {
    @Id
    private String id;
    private String userId;
    private String carId;
    private Instant scheduledAt;
    private String status; // pending | confirmed | cancelled
    private String note;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
