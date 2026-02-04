package com.example.demo.service;

import com.example.demo.model.UrlMapping;
import com.example.demo.repository.UrlRepository;
import com.example.demo.util.Base62Encoder;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Transactional
    public String createShortUrl(String originalUrl) {
        UrlMapping url = new UrlMapping();
        url.setOriginalUrl(originalUrl);
        url.setCreatedAt(LocalDateTime.now());

        // First save to get generated ID
        urlRepository.save(url);

        String code = Base62Encoder.encode(url.getId());
        url.setShortCode(code);

        // Save with short code
        urlRepository.save(url);
        return code;
    }

    @Cacheable(value = "urls", key = "#code")
    public String getOriginalUrl(String code) {
        return urlRepository.findByShortCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Short URL not found: " + code))
                .getOriginalUrl();
    }
}

