package com.renault.car;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("cars")
public class Car {
    @Id
    private String id;
    private String brand;
    private String model;
    private Integer year;
    private String fuelType;
    private String transmission;
    private Integer mileage;
    private List<String> features;
    private String description;
    private List<String> images;
    private Integer price;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
