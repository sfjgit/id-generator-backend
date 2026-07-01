package com.sfj.visiting_card_generator.service;

import com.sfj.visiting_card_generator.model.EmployeeData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {

    public List<EmployeeData> readExcel(MultipartFile file) {

        List<EmployeeData> employees = new ArrayList<>();

        try (
                InputStream is = file.getInputStream();
                Workbook workbook = WorkbookFactory.create(is)
        ) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                EmployeeData employee = new EmployeeData();

                employee.setName(
                        getCellValue(row.getCell(0))
                );

                employee.setDesignation(
                        getCellValue(row.getCell(1))
                );

                employee.setMobile(
                        getCellValue(row.getCell(2))
                );

                employee.setEmail(
                        getCellValue(row.getCell(3))
                );

                employees.add(employee);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return employees;
    }

    public byte[] generateSampleExcel() throws IOException {

        try (
                Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()
        ) {

            Sheet sheet = workbook.createSheet("Bulk Cards");

            String[] headers = {
                    "Name",
                    "Designation",
                    "Mobile",
                    "Email"
            };

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            Object[][] sampleData = {
                    {"Asha Patel", "Manager", "9876543210", "asha@example.com"},
                    {"Rahul Sharma", "Developer", "9123456780", "rahul@example.com"}
            };

            for (int rowIndex = 0; rowIndex < sampleData.length; rowIndex++) {
                Row row = sheet.createRow(rowIndex + 1);
                for (int colIndex = 0; colIndex < sampleData[rowIndex].length; colIndex++) {
                    row.createCell(colIndex).setCellValue(String.valueOf(sampleData[rowIndex][colIndex]));
                }
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private String getCellValue(Cell cell) {

        if (cell == null) {
            return "";
        }

        return switch (cell.getCellType()) {

            case STRING ->
                    cell.getStringCellValue();

            case NUMERIC ->
                    String.valueOf(
                            (long) cell.getNumericCellValue()
                    );

            default ->
                    "";
        };
    }
}