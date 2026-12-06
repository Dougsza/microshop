package com.doug.microshop.product.api;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/csrf")
public class CsrfController {

    @GetMapping
    public CsrfToken getToken(CsrfToken csrfToken) {
        return csrfToken;
    }
}