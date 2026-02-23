package com.urlshortener.service;

import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlService {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    @Autowired
    private UrlRepository urlRepository;

    /**
     * Creates a shortened URL.
     * If customAlias is provided, uses it; otherwise generates a random code.
     */
    public Url createShortUrl(String originalUrl, String customAlias) {
        String shortCode;

        if (customAlias != null && !customAlias.isBlank()) {
            // Validate custom alias
            if (!customAlias.matches("^[a-zA-Z0-9_-]{3,20}$")) {
                throw new IllegalArgumentException("Alias must be 3–20 characters (letters, numbers, - or _).");
            }
            if (urlRepository.existsByShortCode(customAlias)) {
                throw new IllegalArgumentException("This alias is already taken. Try another.");
            }
            shortCode = customAlias;
        } else {
            // Generate a unique random code
            shortCode = generateUniqueCode();
        }

        Url url = new Url(originalUrl, shortCode);
        return urlRepository.save(url);
    }

    /**
     * Finds original URL by short code and increments click count.
     */
    public Optional<Url> getAndTrack(String shortCode) {
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        urlOpt.ifPresent(url -> {
            url.setClickCount(url.getClickCount() + 1);
            urlRepository.save(url);
        });
        return urlOpt;
    }

    /**
     * Returns 10 most recently created links.
     */
    public List<Url> getRecentLinks() {
        return urlRepository.findTop10ByOrderByCreatedAtDesc();
    }

    private String generateUniqueCode() {
        Random random = new Random();
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            code = sb.toString();
        } while (urlRepository.existsByShortCode(code));
        return code;
    }
}
