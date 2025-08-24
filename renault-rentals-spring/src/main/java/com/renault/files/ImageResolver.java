package com.renault.files;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class ImageResolver {

    private final Path slikeDir;

    public ImageResolver(@Value("${app.slike-dir}") String slikeDir) throws IOException {
        this.slikeDir = Path.of(slikeDir).toAbsolutePath().normalize();
        Files.createDirectories(this.slikeDir);
        Files.createDirectories(this.slikeDir.resolve("carousel"));
        Files.createDirectories(this.slikeDir.resolve("cars"));
    }

    public List<String> resolveCarousel() {
        String[] candidates = new String[]{"hero-image1","hero-image2","hero-image3","hero-image4"};
        List<String> out = new ArrayList<>();
        for (String base : candidates) {
            String url = findByBasename(base);
            if (url != null) out.add(url);
        }
        return out;
    }

    public String resolveModelImage(String brand, String model) {
        String b = brand == null ? "" : brand.trim();
        String m = model == null ? "" : model.trim();
        String norm = (b + " " + m).trim();
        if (norm.isEmpty()) return null;

        String[] variants = new String[]{
                norm,
                norm.replace(" ", "-"),
                norm.replace(" ", "_"),
                norm.toUpperCase(),
                norm.toLowerCase(),
                m, b
        };
        for (String v : variants) {
            String url = findByBasename(v);
            if (url != null) return url;
        }
        return null;
    }

    private String findByBasename(String basename) {
        String[] folders = new String[]{"carousel", "cars", ""};
        String[] exts = new String[]{".jpg",".jpeg",".png",".webp"};
        for (String folder : folders) {
            for (String ext : exts) {
                Path p = (folder.isEmpty() ? slikeDir : slikeDir.resolve(folder)).resolve(basename + ext);
                if (Files.exists(p)) {
                    String rel = slikeDir.relativize(p).toString().replace('\\', '/'); // <— ispravljeno
                    return "/slike/" + rel;
                }
            }
        }
        return null;
    }
}
