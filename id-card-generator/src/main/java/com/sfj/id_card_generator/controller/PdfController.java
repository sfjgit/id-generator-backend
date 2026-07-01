package com.sfj.id_card_generator.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

@RestController
public class PdfController {

@GetMapping("/api/download-pdf")
public ResponseEntity<InputStreamResource> downloadPdf()
        throws Exception {

    String fileName =
            CardController.latestEmployeeId
                    + "-ID-Card.pdf";

    File pdfFile =
            new File(
                    "generated-cards/"
                            + fileName);

    Image front =
            Image.getInstance(
                    "generated-cards/front-card.png");

    Rectangle pageSize =
            new Rectangle(
                    front.getWidth(),
                    front.getHeight());

    Document document =
            new Document(
                    pageSize,
                    0,
                    0,
                    0,
                    0);

    PdfWriter.getInstance(
            document,
            new FileOutputStream(pdfFile));

    document.open();

    front.setAbsolutePosition(0, 0);

    document.add(front);

    document.newPage();

    Image back =
            Image.getInstance(
                    "generated-cards/back-card.png");

    back.setAbsolutePosition(0, 0);

    document.add(back);

    document.close();

    InputStreamResource resource =
            new InputStreamResource(
                    new FileInputStream(pdfFile));

    return ResponseEntity.ok()
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename="
                            + fileName)
            .contentType(
                    MediaType.APPLICATION_PDF)
            .body(resource);
}

}