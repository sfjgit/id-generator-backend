package com.sfj.id_card_generator.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;

@RestController
public class DownloadController {

    @GetMapping("/api/download-zip")
    public ResponseEntity<InputStreamResource> downloadZip()
            throws Exception {

        File zipFile =
                new File(
                        "generated-cards/id-card.zip");

        ZipOutputStream zos =
                new ZipOutputStream(
                        new FileOutputStream(zipFile));

        addFileToZip(
                zos,
                new File(
                        "generated-cards/front-card.png"));

        addFileToZip(
                zos,
                new File(
                        "generated-cards/back-card.png"));

        // ensure combined PDF exists (same as /api/download-pdf)
        String pdfFileName =
                CardController.latestEmployeeId
                        + "-ID-Card.pdf";

        File pdfFile =
                new File(
                        "generated-cards/" + pdfFileName);

        if (!pdfFile.exists()) {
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
        }

        addFileToZip(zos, pdfFile);

        zos.close();

        InputStreamResource resource =
                new InputStreamResource(
                        new FileInputStream(zipFile));

        String downloadFileName =
                CardController.latestEmployeeId
                        + "-ID-Card.zip";

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename="
                                + downloadFileName)
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private void addFileToZip(
            ZipOutputStream zos,
            File file)
            throws Exception {

        FileInputStream fis =
                new FileInputStream(file);

        zos.putNextEntry(
                new ZipEntry(file.getName()));

        byte[] buffer =
                new byte[1024];

        int length;

        while ((length =
                fis.read(buffer)) > 0) {

            zos.write(
                    buffer,
                    0,
                    length);
        }

        zos.closeEntry();

        fis.close();
    }
}