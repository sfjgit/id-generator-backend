package com.sfj.id_card_generator.controller;

import com.sfj.id_card_generator.dto.GenerateCardRequest;
import com.sfj.id_card_generator.service.TemplateRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class CardController {

    @Autowired
    private TemplateRenderer templateRenderer;

    public static String latestEmployeeId = "employee";

    @PostMapping("/generate-card")
    public ResponseEntity<String> generateCard(
            @RequestBody GenerateCardRequest request) {

        try {

            latestEmployeeId =
                    request.getEmployeeId();

            templateRenderer.generateEmployeeCard(
                    request
            );

            return ResponseEntity.ok(
                    "Card Generated Successfully"
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.badRequest()
                    .body(
                            "Error : "
                                    + e.getMessage()
                    );
        }
    }
}