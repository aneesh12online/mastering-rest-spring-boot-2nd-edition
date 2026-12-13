package com.aneesh.rest.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    public record Greeting(String message) {}

    @GetMapping("/hello")
    public String hello() {
        return "Hello, REST!";
    }

    @GetMapping("/hello/{name}")
    public Greeting helloName(@PathVariable String name) {
        return new Greeting("Hello, " + name + "!");
    }
}
