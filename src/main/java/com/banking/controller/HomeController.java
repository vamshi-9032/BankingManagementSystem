package com.banking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home Controller - handles the root/home page.
 */
@Controller
public class HomeController {

    /** Landing page */
    @GetMapping({"/", "/home"})
    public String home() {
        return "home";
    }

    /** 403 Access Denied page */
    @GetMapping("/error/403")
    public String accessDenied() {
        return "error/403";
    }
}
