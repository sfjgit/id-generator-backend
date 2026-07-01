package com.sfj.visiting_card_generator.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExcelServiceTest {

    @Test
    void shouldGenerateSampleExcelWithExpectedHeaders() throws Exception {
        ExcelService excelService = new ExcelService();

        byte[] sampleBytes = excelService.generateSampleExcel();

        assertNotNull(sampleBytes);
        assertTrue(sampleBytes.length > 0);

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(sampleBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            assertEquals("Name", headerRow.getCell(0).getStringCellValue());
            assertEquals("Designation", headerRow.getCell(1).getStringCellValue());
            assertEquals("Mobile", headerRow.getCell(2).getStringCellValue());
            assertEquals("Email", headerRow.getCell(3).getStringCellValue());
            assertEquals("Asha Patel", sheet.getRow(1).getCell(0).getStringCellValue());
        }
    }
}
