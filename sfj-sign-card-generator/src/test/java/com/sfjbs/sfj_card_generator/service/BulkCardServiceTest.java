package com.sfjbs.sfj_card_generator.service;

import com.sfjbs.sfj_card_generator.model.Employee;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BulkCardServiceTest {

    @Test
    void readEmployeesShouldReadColumnsByHeaderNameEvenWhenOrderChanges() throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Employees");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Photo Path");
        header.createCell(1).setCellValue("Name");
        header.createCell(2).setCellValue("Role");
        header.createCell(3).setCellValue("Phone");

        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("C:/photos/emp.png");
        row.createCell(1).setCellValue("Ravi");
        row.createCell(2).setCellValue("Developer");
        row.createCell(3).setCellValue("9999999999");

        sheet.createRow(2); // trailing empty row should be ignored

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        MockMultipartFile multipartFile = new MockMultipartFile(
                "excelFile",
                "employees.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new ByteArrayInputStream(out.toByteArray())
        );

        BulkCardService service = new BulkCardService();
        List<Employee> employees = service.readEmployees(multipartFile);

        assertFalse(employees.isEmpty());
        Employee employee = employees.get(0);
        assertEquals("Ravi", employee.getName());
        assertEquals("Developer", employee.getRole());
        assertEquals("9999999999", employee.getPhone());
        assertEquals("C:/photos/emp.png", employee.getPhotoPath());
    }
}
