package com.sfjbs.sfj_card_generator.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SampleFileController {

    @GetMapping("/sample-excel")
    public ResponseEntity<Resource> downloadSampleExcel()
            throws Exception {

        Resource resource =
                new ClassPathResource(
                        "static/sample/sample-employees.xlsx"
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=sample-employees.xlsx"
                )
                .body(resource);
    }
}