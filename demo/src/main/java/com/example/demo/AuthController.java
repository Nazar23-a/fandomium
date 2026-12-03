package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
public class AuthController {

    private final JsonUserService userService;

    public AuthController(JsonUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String displayName,
                             @RequestParam String email,
                             @RequestParam String password,
                             HttpServletRequest request,
                             Model model) {
    // Витягуємо IP-адресу користувача
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        } else {
            clientIp = clientIp.split(",")[0].trim();
        }

    try {
        userService.registerUser(displayName, email, password, clientIp);
        return "redirect:/login?registered";
    } catch (IllegalArgumentException e) {
        // Сюди потрапить точний текст твоєї помилки: про admin, зайнятий email, IP або логін!
        model.addAttribute("error", e.getMessage());
        return "register";
    }
}

    @GetMapping("/profile")
    public String profile(Principal principal, @AuthenticationPrincipal OAuth2User oauthUser, Model model) {
        if (oauthUser != null) {
            String name = oauthUser.getAttribute("name");
            String email = oauthUser.getAttribute("email");
            userService.registerOAuthUser(email, name);
            model.addAttribute("username", name);
        } else {
            String realName = userService.getDisplayName(principal.getName());
            model.addAttribute("username", realName);
        }
        return "profile";
    }

    // --- НОВІ API-МЕТОДИ ДЛЯ ОБРАНОГО ---

    private String resolveUsername(Principal principal, OAuth2User oauthUser) {
        if (oauthUser != null) {
            return oauthUser.getAttribute("email");
        }
        return principal != null ? principal.getName() : null;
    }

    @GetMapping("/api/favorites")
    @ResponseBody
    public ResponseEntity<List<String>> getFavorites(Principal principal, @AuthenticationPrincipal OAuth2User oauthUser) {
        String username = resolveUsername(principal, oauthUser);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.getUserFavorites(username));
    }

    @PostMapping("/api/favorites")
    @ResponseBody
    public ResponseEntity<List<String>> toggleFavorite(@RequestParam("id") String fandomId,
                                                       Principal principal,
                                                       @AuthenticationPrincipal OAuth2User oauthUser) {
        String username = resolveUsername(principal, oauthUser);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.toggleFavorite(username, fandomId));
    }
}