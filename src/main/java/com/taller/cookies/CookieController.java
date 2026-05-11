package com.taller.cookies;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CookieController {

    // 1. LOGIN — crea la cookie
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest req,
            HttpServletResponse response) {

        if (!"admin".equals(req.username())) {
            return ResponseEntity.status(401).body("Credenciales inválidas");
        }

        Cookie cookie = new Cookie("sessionId", "token-seguro-123");
        cookie.setHttpOnly(true);   // no accesible por JavaScript
        cookie.setSecure(false);    // cambiar a true en producción con HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(3600);     // expira en 1 hora
        response.addCookie(cookie);

        return ResponseEntity.ok("Login exitoso");
    }

    // 2. DASHBOARD — lee la cookie
    @GetMapping("/dashboard")
    public ResponseEntity<String> dashboard(
            @CookieValue(name = "sessionId", required = false) String sessionId) {

        if (sessionId == null) {
            return ResponseEntity.status(401).body("No autorizado: sin cookie de sesión");
        }

        return ResponseEntity.ok("Bienvenido. Session: " + sessionId);
    }

    // 3. LOGOUT — elimina la cookie
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {

        Cookie cookie = new Cookie("sessionId", "");
        cookie.setMaxAge(0);    // expira inmediatamente
        cookie.setPath("/");
        response.addCookie(cookie);

        return ResponseEntity.ok("Sesión cerrada");
    }
}