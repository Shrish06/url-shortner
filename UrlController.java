package com.urlshortener.controller;

import com.urlshortener.model.Url;
import com.urlshortener.service.UrlService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")  // Allow frontend to call API
public class UrlController {

    @Autowired
    private UrlService urlService;

    /**
     * POST /api/shorten
     * Body: { "originalUrl": "...", "customAlias": "..." }
     * Creates a new short URL.
     */
    @PostMapping("/api/shorten")
    public ResponseEntity<?> shortenUrl(@RequestBody ShortenRequest request) {
        if (request.getOriginalUrl() == null || request.getOriginalUrl().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "URL is required."));
        }

        // Basic URL validation
        String url = request.getOriginalUrl().trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return ResponseEntity.badRequest().body(Map.of("message", "URL must start with http:// or https://"));
        }

        try {
            Url saved = urlService.createShortUrl(url, request.getCustomAlias());
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * GET /api/links
     * Returns the 10 most recently created links.
     */
    @GetMapping("/api/links")
    public ResponseEntity<List<Url>> getRecentLinks() {
        return ResponseEntity.ok(urlService.getRecentLinks());
    }

    /**
     * GET /{shortCode}
     * Redirects to the original URL (301 redirect).
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        Optional<Url> urlOpt = urlService.getAndTrack(shortCode);

        if (urlOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Short link not found."));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(urlOpt.get().getOriginalUrl()));
        return new ResponseEntity<>(headers, HttpStatus.MOVED_PERMANENTLY);
    }

    // DTO for request body
    static class ShortenRequest {
        private String originalUrl;
        private String customAlias;

        public String getOriginalUrl() { return originalUrl; }
        public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

        public String getCustomAlias() { return customAlias; }
        public void setCustomAlias(String customAlias) { this.customAlias = customAlias; }
    }
}
