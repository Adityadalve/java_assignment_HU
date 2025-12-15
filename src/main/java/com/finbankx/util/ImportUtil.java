package com.finbankx.util;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Utility for parsing CSV and XLSX files for user import.
 */
public class ImportUtil {
    
    /**
     * Parse CSV file and return list of records.
     * Expected columns: email, role, firstName, lastName, phone (optional)
     */
    public static List<UserImportRecord> parseCsv(InputStream inputStream) throws Exception {
        List<UserImportRecord> records = new ArrayList<>();
        
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {
            
            for (CSVRecord record : parser) {
                UserImportRecord importRecord = new UserImportRecord();
                importRecord.setEmail(getValue(record, "email"));
                importRecord.setRole(getValue(record, "role"));
                importRecord.setFirstName(getValue(record, "firstName"));
                importRecord.setLastName(getValue(record, "lastName"));
                importRecord.setPhone(getValue(record, "phone")); // Optional
                records.add(importRecord);
            }
        }
        
        return records;
    }
    
    /**
     * Parse XLSX file and return list of records.
     * Expected columns: email, role, firstName, lastName, phone (optional)
     */
    public static List<UserImportRecord> parseXlsx(InputStream inputStream) throws Exception {
        List<UserImportRecord> records = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            
            // Skip header row
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }
            
            // Find column indices from header
            Row headerRow = sheet.getRow(0);
            int emailCol = findColumnIndex(headerRow, "email");
            int roleCol = findColumnIndex(headerRow, "role");
            int firstNameCol = findColumnIndex(headerRow, "firstName");
            int lastNameCol = findColumnIndex(headerRow, "lastName");
            int phoneCol = findColumnIndex(headerRow, "phone");
            
            if (emailCol == -1 || roleCol == -1 || firstNameCol == -1 || lastNameCol == -1) {
                throw new IllegalArgumentException("Missing required columns. Required: email, role, firstName, lastName");
            }
            
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                UserImportRecord importRecord = new UserImportRecord();
                importRecord.setEmail(getCellValue(row, emailCol));
                importRecord.setRole(getCellValue(row, roleCol));
                importRecord.setFirstName(getCellValue(row, firstNameCol));
                importRecord.setLastName(getCellValue(row, lastNameCol));
                if (phoneCol != -1) {
                    importRecord.setPhone(getCellValue(row, phoneCol));
                }
                records.add(importRecord);
            }
        }
        
        return records;
    }
    
    private static String getValue(CSVRecord record, String columnName) {
        try {
            String value = record.get(columnName);
            return value != null && !value.trim().isEmpty() ? value.trim() : null;
        } catch (IllegalArgumentException e) {
            return null; // Column not found
        }
    }
    
    private static String getCellValue(Row row, int columnIndex) {
        if (columnIndex == -1) {
            return null;
        }
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                String value = cell.getStringCellValue();
                return value != null && !value.trim().isEmpty() ? value.trim() : null;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // Convert to string, removing decimal if it's a whole number
                    double numValue = cell.getNumericCellValue();
                    if (numValue == (long) numValue) {
                        return String.valueOf((long) numValue);
                    } else {
                        return String.valueOf(numValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
    
    private static int findColumnIndex(Row headerRow, String columnName) {
        if (headerRow == null) {
            return -1;
        }
        for (Cell cell : headerRow) {
            if (cell != null && cell.getCellType() == CellType.STRING) {
                String headerValue = cell.getStringCellValue().trim();
                if (headerValue.equalsIgnoreCase(columnName)) {
                    return cell.getColumnIndex();
                }
            }
        }
        return -1;
    }
    
    /**
     * Data class for a single user import record.
     */
    public static class UserImportRecord {
        private String email;
        private String role;
        private String firstName;
        private String lastName;
        private String phone;
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
        
        public String getFirstName() {
            return firstName;
        }
        
        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }
        
        public String getLastName() {
            return lastName;
        }
        
        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
}

