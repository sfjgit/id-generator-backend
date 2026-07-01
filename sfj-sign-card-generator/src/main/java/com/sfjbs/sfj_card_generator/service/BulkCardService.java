package com.sfjbs.sfj_card_generator.service;

import com.sfjbs.sfj_card_generator.model.Employee;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BulkCardService {

    public List<Employee> readEmployees(
            MultipartFile excelFile
    ) throws Exception {

        List<Employee> employees =
                new ArrayList<>();

        InputStream inputStream =
                excelFile.getInputStream();

        Workbook workbook =
                new XSSFWorkbook(inputStream);

        Sheet sheet =
                workbook.getSheetAt(0);

        if(sheet.getLastRowNum() < 1){
            workbook.close();
            return employees;
        }

        Row headerRow = sheet.getRow(0);
        Map<String, Integer> headerIndexes = new HashMap<>();

        if(headerRow != null){
            for(int i = 0; i < headerRow.getLastCellNum(); i++){
                Cell cell = headerRow.getCell(i);
                if(cell == null){
                    continue;
                }

                String rawHeader = getCellValue(cell);
                String normalizedHeader = normalizeHeader(rawHeader);
                String mappedHeader = getHeaderName(normalizedHeader);

                if(mappedHeader != null){
                    headerIndexes.put(mappedHeader, i);
                }
            }
        }

        validateRequiredHeaders(headerIndexes);

        for(int i = 1; i <= sheet.getLastRowNum(); i++){

            Row row = sheet.getRow(i);

            if(row == null){
                continue;
            }

            String name =
                    getCellValue(row, getHeaderIndex(headerIndexes, "name"));

            String role =
                    getCellValue(row, getHeaderIndex(headerIndexes, "role"));

            String phone =
                    getCellValue(row, getHeaderIndex(headerIndexes, "phone"));

            String photoPath =
                    getCellValue(row, getHeaderIndex(headerIndexes, "photoPath"));

            if(name.isBlank() && role.isBlank() && phone.isBlank() && photoPath.isBlank()){
                continue;
            }

            Employee employee =
                    new Employee(
                            name,
                            role,
                            phone,
                            photoPath
                    );

            employees.add(employee);
        }

        workbook.close();

        return employees;
    }

    private int getHeaderIndex(Map<String, Integer> headerIndexes, String headerName) {
        return headerIndexes.getOrDefault(headerName, -1);
    }

    private void validateRequiredHeaders(Map<String, Integer> headerIndexes) {
        Set<String> required = Set.of("name", "role", "phone", "photoPath");
        for(String requiredHeader : required){
            if(!headerIndexes.containsKey(requiredHeader)){
                throw new IllegalArgumentException(
                        "Missing required Excel header: " + requiredHeader +
                        ". Use Name, Role, Phone, PhotoPath (or similar aliases)."
                );
            }
        }
    }

    private String normalizeHeader(String header) {
        if(header == null){
            return "";
        }
        return header
                .trim()
                .toLowerCase()
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "");
    }

    private String getHeaderName(String normalizedHeader) {
        return switch (normalizedHeader) {
            case "name", "employeename", "fullname" -> "name";
            case "role", "designation", "position" -> "role";
            case "phone", "phonenumber", "mobile", "mobilenumber", "contact" -> "phone";
            case "photopath", "photo", "image", "imagepath", "photourl", "photofile", "photo url" -> "photoPath";
            default -> null;
        };
    }

    private String getCellValue(Row row, int index) {
        if(row == null || index < 0){
            return "";
        }

        return getCellValue(row.getCell(index));
    }

    private String getCellValue(Cell cell){

        if(cell == null){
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