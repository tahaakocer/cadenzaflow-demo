package com.pia.example_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/example")
public class ExampleController {

    @PostMapping
    ResponseEntity<GeneralResponse<String>> exampleEndpoint(@RequestBody ExampleRequest request) {
        String fullName = request.getName() + " " + request.getLastName();

        return ResponseEntity.ok(GeneralResponse.<String>builder().
                code("200").
                message("Example endpoint reached").
                data(fullName).
                build());
    }
}
