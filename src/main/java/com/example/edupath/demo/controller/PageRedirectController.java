package com.example.edupath.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageRedirectController {

    @GetMapping({"/junior.html", "/senior.html"})
    public String redirectLegacyPortalToStudent() {
        return "redirect:/student.html";
    }
}
