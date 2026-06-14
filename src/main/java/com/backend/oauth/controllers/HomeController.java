package com.backend.oauth.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("")
    public String home(){
        return "Hello, this is home";
    }

    @GetMapping("/")
    public String secured(){
        return "This is secured url";
    }
}
