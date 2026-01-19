package com.payments.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/payment.html"})
    public String loadIndexPage() {
        return "index.html";
    }
}