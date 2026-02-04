package com.example.demo.controller;

import com.example.demo.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/shorten")
    public String shorten(@RequestParam("url") String url) {
        return urlService.createShortUrl(url);
    }

    @PostMapping("/shorten/full")
    public String shortenAndReturnFullUrl(@RequestParam("url") String url) {
        String code = urlService.createShortUrl(url);
        return "http://localhost:8080/" + code;
    }

    @org.springframework.web.bind.annotation.GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable("code") String code) {
        String original = urlService.getOriginalUrl(code);
        return ResponseEntity.status(302)
                .header("Location", original)
                .build();
    }
}

