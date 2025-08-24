package com.renault.ad;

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
@Document("ads")
public class Ad {
    @Id
    private String id;
    private String title;
    private String carId;
    private String seller;
    private Integer price;
    private String status; // active | reserved | sold | archived
    private String rentedBy; // userId or null
    private Instant rentedAt;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
