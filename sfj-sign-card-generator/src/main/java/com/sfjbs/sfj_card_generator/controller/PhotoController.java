package com.sfjbs.sfj_card_generator.controller;

import java.io.File;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PhotoController {

    @GetMapping("/photo")
    public ResponseEntity<Resource> getPhoto(
            @RequestParam String path
    ) {

        File file = new File(path);

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource =
                new FileSystemResource(file);

        String lower =
                file.getName().toLowerCase();

        MediaType type =
                MediaType.IMAGE_JPEG;

        if(lower.endsWith(".png")){
            type = MediaType.IMAGE_PNG;
        }

        return ResponseEntity.ok()
                .contentType(type)
                .body(resource);
    }
}