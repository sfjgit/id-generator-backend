package com.sfj.visiting_card_generator.controller;

import com.sfj.visiting_card_generator.model.EmployeeData;
import com.sfj.visiting_card_generator.service.ExcelService;
import com.sfj.visiting_card_generator.service.GeneratedFileCleanupService;
import com.sfj.visiting_card_generator.service.ImageGeneratorService;
import com.sfj.visiting_card_generator.service.PdfService;
import com.sfj.visiting_card_generator.service.ZipService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class VisitingCardController {

    private final ExcelService excelService;
    private final GeneratedFileCleanupService cleanupService;
    private final ImageGeneratorService imageGeneratorService;
    private final PdfService pdfService;
    private final ZipService zipService;

    private String lastGeneratedPdf = null;
    private String lastGeneratedZip = null;

    public VisitingCardController(
            ExcelService excelService,
            GeneratedFileCleanupService cleanupService,
            ImageGeneratorService imageGeneratorService,
            PdfService pdfService,
            ZipService zipService) {

        this.excelService = excelService;
        this.cleanupService = cleanupService;
        this.imageGeneratorService = imageGeneratorService;
        this.pdfService = pdfService;
        this.zipService = zipService;
    }

    @PostMapping("/generate-single")
    public String generateSingleCard(
            @RequestBody EmployeeData employee) {

        cleanupService.cleanGeneratedFolder();

        imageGeneratorService.generateCard(employee);

        String employeeName =
                employee.getName()
                        .replace(" ", "_");

        lastGeneratedPdf =
                pdfService.generateEmployeePdf(
                        employeeName
                );

        return "Single Visiting Card Generated Successfully";
    }

    @PostMapping("/upload")
    public List<String> uploadExcel(
            @RequestParam("file") MultipartFile file) {

        cleanupService.cleanGeneratedFolder();

        List<EmployeeData> employees =
                excelService.readExcel(file);

        List<String> generatedPdfs =
                new ArrayList<>();

        for (EmployeeData employee : employees) {

            imageGeneratorService.generateCard(
                    employee
            );

            String employeeName =
                    employee.getName()
                            .replace(" ", "_");

            String pdfName =
                    pdfService.generateEmployeePdf(
                            employeeName
                    );

            generatedPdfs.add(pdfName);
        }

        lastGeneratedZip =
                zipService.generateZip();

        return generatedPdfs;
    }

    @GetMapping("/download-sample-excel")
    public ResponseEntity<byte[]> downloadSampleExcel()
            throws Exception {

        byte[] excelBytes = excelService.generateSampleExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData(
                "attachment",
                "bulk-visiting-card-sample.xlsx"
        );
        headers.setContentType(
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
    }

    @GetMapping("/download-pdf")
    public ResponseEntity<InputStreamResource> downloadPdf()
            throws Exception {

        if (lastGeneratedPdf == null) {

            throw new RuntimeException(
                    "No PDF Generated Yet"
            );
        }

        File pdfFile =
                new File(
                        "generated/" + lastGeneratedPdf
                );

        InputStreamResource resource =
                new InputStreamResource(
                        new FileInputStream(pdfFile)
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename="
                                + pdfFile.getName()
                )
                .contentLength(pdfFile.length())
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .body(resource);
    }

    @GetMapping("/download-pdf/{fileName}")
    public ResponseEntity<InputStreamResource> downloadEmployeePdf(
            @PathVariable String fileName)
            throws Exception {

        File pdfFile =
                new File(
                        "generated/" + fileName
                );

        InputStreamResource resource =
                new InputStreamResource(
                        new FileInputStream(pdfFile)
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename="
                                + pdfFile.getName()
                )
                .contentLength(pdfFile.length())
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .body(resource);
    }

    @GetMapping("/download-zip")
    public ResponseEntity<InputStreamResource> downloadZip()
            throws Exception {

        if (lastGeneratedZip == null) {

            throw new RuntimeException(
                    "No ZIP Generated Yet"
            );
        }

        File zipFile =
                new File(
                        "generated/" + lastGeneratedZip
                );

        InputStreamResource resource =
                new InputStreamResource(
                        new FileInputStream(zipFile)
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename="
                                + zipFile.getName()
                )
                .contentLength(zipFile.length())
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(resource);
    }
}