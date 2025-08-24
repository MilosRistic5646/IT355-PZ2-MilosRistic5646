package com.renault;

import com.renault.ad.Ad;
import com.renault.ad.AdRepository;
import com.renault.car.Car;
import com.renault.car.CarRepository;
import com.renault.user.User;
import com.renault.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;
import java.util.stream.Collectors;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner initAll(UserRepository users,
                              PasswordEncoder encoder,
                              CarRepository cars,
                              AdRepository ads) {
        return args -> {
            // === USERS ===
            users.findByEmail("admin@local.test").ifPresentOrElse(u -> {}, () -> {
                var admin = User.builder()
                        .name("Admin")
                        .email("admin@local.test")
                        .passwordHash(encoder.encode("test1234"))
                        .role("admin")
                        .build();
                users.save(admin);
                System.out.println("✅ Seeded admin: admin@local.test / test1234");
            });

            users.findByEmail("user@local.test").ifPresentOrElse(u -> {}, () -> {
                var user = User.builder()
                        .name("Milos")
                        .email("user@local.test")
                        .passwordHash(encoder.encode("test1234"))
                        .role("user")
                        .build();
                users.save(user);
                System.out.println("✅ Seeded user: user@local.test / test1234");
            });

            // === CARS + ADS ===
            // Postojeće (da izbegnemo duplikate po brand+model+year)
            var existing = cars.findAll().stream()
                    .collect(Collectors.toMap(
                            c -> key(c.getBrand(), c.getModel(), c.getYear()),
                            c -> c,
                            (a,b) -> a,
                            LinkedHashMap::new
                    ));

            // Spisak modela sa cenama/atributima i eksplicitnim putanjama do slika
            // (fajlovi treba da postoje u <app.slike-dir>/cars/)
            List<CarSpec> specs = List.of(
                    spec("Renault","Austral", 2023, 60, "hybrid","automatic", 12000, "/slike/cars/AUSTRAL.jpg"),
                    spec("Renault","Arkana", 2022, 55, "hybrid","automatic", 18000, "/slike/cars/Arkana.jpg"),
                    spec("Renault","Captur", 2021, 48, "hybrid","automatic", 15000, "/slike/cars/CAPTUR.jpg"),
                    spec("Renault","Clio",   2020, 35, "petrol","manual",    18500, "/slike/cars/CLIO.jpg"),
                    spec("Renault","Espace", 2019, 70, "diesel","automatic", 62000, "/slike/cars/Espace.jpg"),
                    spec("Renault","Fluence",2016, 38, "diesel","manual",    82000, "/slike/cars/Fluence.jpg"),
                    spec("Renault","Kadjar", 2019, 50, "petrol","manual",    42000, "/slike/cars/Kadjar.jpg"),
                    spec("Renault","Koleos", 2018, 55, "diesel","automatic", 69000, "/slike/cars/Koleos.jpg"),
                    spec("Renault","Laguna", 2014, 45, "diesel","manual",   125000, "/slike/cars/Laguna.jpg"),
                    spec("Renault","Megane", 2019, 40, "diesel","manual",    42000, "/slike/cars/MEGANE.jpg"),
                    spec("Renault","Rafale", 2024, 75, "hybrid","automatic",  8000, "/slike/cars/RAFALE.jpg"),
                    spec("Renault","Scenic", 2020, 50, "diesel","manual",    51000, "/slike/cars/Scenic.jpg"),
                    spec("Renault","Talisman",2018,55, "diesel","automatic", 65000, "/slike/cars/Talisman.jpg"),
                    spec("Renault","Zoe",    2021, 30, "electric","automatic",22000, "/slike/cars/Zoe.jpg")
            );

            int addedCars = 0, addedAds = 0;
            for (CarSpec s : specs) {
                String k = key(s.brand, s.model, s.year);
                if (existing.containsKey(k)) continue; // preskoči duplikat

                Car car = Car.builder()
                        .brand(s.brand)
                        .model(s.model)
                        .year(s.year)
                        .fuelType(s.fuelType)
                        .transmission(s.transmission)
                        .mileage(s.mileage)
                        .features(defaultFeaturesFor(s))
                        .description(defaultDescriptionFor(s))
                        .price(s.price)
                        .images(List.of(s.imageUrl)) // postavi sliku direktno (front je odmah vidi)
                        .build();
                car = cars.save(car);
                existing.put(k, car);
                addedCars++;

                // automatski napravi aktivan oglas
                String title = s.brand + " " + s.model + " " + s.year;
                Ad ad = Ad.builder()
                        .title(title)
                        .carId(car.getId())
                        .price(car.getPrice())
                        .seller("Admin")
                        .status("active")
                        .build();
                ads.save(ad);
                addedAds++;
            }

            System.out.println("✅ Seed done: +" + addedCars + " cars, +" + addedAds + " ads");
            System.out.println("ℹ️  Uveri se da postoje fajlovi slika u <app.slike-dir>/cars/ (npr. AUSTRAL.jpg, CLIO.jpg, MEGANE.jpg …)");
        };
    }

    private static String key(String brand, String model, Integer year) {
        return (safe(brand) + "|" + safe(model) + "|" + String.valueOf(year)).toLowerCase(Locale.ROOT).trim();
    }
    private static String safe(String s) { return s == null ? "" : s.trim(); }

    private static List<String> defaultFeaturesFor(CarSpec s) {
        // minimalistički set; slobodno prilagodi
        List<String> base = new ArrayList<>(List.of("ABS","Bluetooth","Airbags"));
        if ("automatic".equalsIgnoreCase(s.transmission)) base.add("Cruise Control");
        if ("hybrid".equalsIgnoreCase(s.fuelType) || "electric".equalsIgnoreCase(s.fuelType)) base.add("EV mode");
        return base;
    }

    private static String defaultDescriptionFor(CarSpec s) {
        return "%s %s %d • %s • %s".formatted(s.brand, s.model, s.year, s.fuelType, s.transmission);
    }

    private static CarSpec spec(String brand, String model, int year, int price,
                                String fuelType, String transmission, int mileage,
                                String imageUrl) {
        return new CarSpec(brand, model, year, price, fuelType, transmission, mileage, imageUrl);
    }

    private record CarSpec(String brand, String model, int year, int price,
                           String fuelType, String transmission, int mileage,
                           String imageUrl) {}
}
