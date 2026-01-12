package com.tutorial.reactiveweb2

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {

    @GetMapping("/hello")
    fun hello(): String {
        System.out.println("Hello World!");
        return "Hello World!";
    }
}
