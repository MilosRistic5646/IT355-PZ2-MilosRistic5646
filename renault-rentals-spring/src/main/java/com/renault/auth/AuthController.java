package com.renault.auth;

import com.renault.security.JwtService;
import com.renault.user.User;
import com.renault.user.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterReq req, HttpServletResponse resp) {
        if (req.name == null || req.name.isBlank() || req.password == null || req.password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error","Missing fields"));
        }
        String email = req.email != null ? req.email.trim().toLowerCase() : null;

        var user = User.builder()
                .name(req.name.trim())
                .email(email)
                .username(null)
                .passwordHash(passwordEncoder.encode(req.password))
                .role("user")
                .build();
        user = userRepository.save(user);

        String token = issue(user);
        setAuthCookie(resp, token);
        return ResponseEntity.status(201).body(Map.of("token", token, "user", sanitize(user)));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req, HttpServletResponse resp) {
        if (req.email == null || req.password == null) {
            return ResponseEntity.badRequest().body(Map.of("error","Missing credentials"));
        }
        var user = userRepository.findByEmail(req.email.trim().toLowerCase())
                .orElse(null);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(req.password, user.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        }

        String token = issue(user);
        setAuthCookie(resp, token);
        return ResponseEntity.ok(Map.of("token", token, "user", sanitize(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestParam(value="verbose", required=false) Boolean verbose,
                                @RequestHeader(value="Authorization", required=false) String authHeader) {
        var ctx = org.springframework.security.core.context.SecurityContextHolder.getContext();
        var auth = ctx.getAuthentication();
        if (auth == null || auth.getPrincipal() == null || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("error","Unauthorized"));
        }
        String userId = auth.getName();
        var user = userRepository.findById(userId).orElse(null);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error","Unauthorized"));
        return ResponseEntity.ok(Map.of("user", sanitize(user)));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse resp) {
        Cookie cookie = new Cookie("token", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        resp.addCookie(cookie);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private String issue(User user) {
        Map<String,Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("role", user.getRole());
        claims.put("name", user.getName());
        claims.put("email", user.getEmail());
        return jwtService.generateToken(claims);
    }

    private Map<String,Object> sanitize(User u) {
        Map<String,Object> m = new HashMap<>();
        // uključujemo i id i _id da MERN frontovi rade bez izmene
        m.put("id", u.getId());
        m.put("_id", u.getId());
        m.put("name", u.getName());
        m.put("email", u.getEmail());
        m.put("role", u.getRole());
        return m;
    }

    private void setAuthCookie(HttpServletResponse resp, String token) {
        Cookie cookie = new Cookie("token", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        resp.addCookie(cookie);
    }

    @Data
    static class RegisterReq { @NotBlank public String name; @Email public String email; @NotBlank public String password; }
    @Data
    static class LoginReq { @Email public String email; @NotBlank public String password; }
}
