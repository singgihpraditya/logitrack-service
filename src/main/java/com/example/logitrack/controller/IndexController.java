package com.example.logitrack.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller untuk Thymeleaf landing page.
 * Menampilkan halaman selamat datang dengan link ke Swagger, H2 Console, dan API docs.
 */
@Hidden
@Controller
public class IndexController {

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("version", "v1.0.0 · Spring Boot 3.2.3 · Java 17");
        return "index";
    }
}
