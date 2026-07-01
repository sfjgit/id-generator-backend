package com.sfjbs.sfj_card_generator.controller;

import java.util.List;
import com.sfjbs.sfj_card_generator.model.Employee;
import com.sfjbs.sfj_card_generator.service.BulkCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cards")
public class BulkCardController {

    @Autowired
    private BulkCardService bulkCardService;

    @PostMapping("/generate-bulk")
    public ResponseEntity<?> generateBulkCards(

            @RequestParam("excelFile")
            MultipartFile excelFile
    ) {

        try {

            List<Employee> employees =
                    bulkCardService.readEmployees(
                            excelFile
                    );

            return ResponseEntity.ok(
                    employees
            );

        } catch (Exception e) {

            return ResponseEntity.status(500)
                    .body("Bulk generation error: " + e.getMessage());

        }
    }
}