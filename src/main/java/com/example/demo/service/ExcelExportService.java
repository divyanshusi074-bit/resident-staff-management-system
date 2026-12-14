package com.example.demo.service;

import com.example.demo.entity.Resident;
import com.example.demo.entity.Staff;
import com.example.demo.repository.ResidentRepository;
import com.example.demo.repository.StaffRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

    @Service
    public class ExcelExportService {

        private final ResidentRepository residentRepository;
        private final StaffRepository staffRepository;

        private static final DateTimeFormatter DATE_FORMAT =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        public ExcelExportService(
                ResidentRepository residentRepository,
                StaffRepository staffRepository) {

            this.residentRepository = residentRepository;
            this.staffRepository = staffRepository;
        }

        public byte[] exportResidents() {

            List<Resident> residents = residentRepository.findAll();

            try (Workbook workbook = new XSSFWorkbook();
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.createSheet("Residents");

                String[] columns = {
                        "ID", "Name", "Email", "Phone",
                        "Flat Number", "Created At", "Updated At"
                };

                createHeader(sheet, columns, createHeaderStyle(workbook));

                int rowNum = 1;

                for (Resident resident : residents) {

                    Row row = sheet.createRow(rowNum++);

                    row.createCell(0).setCellValue(resident.getId());
                    row.createCell(1).setCellValue(safe(resident.getName()));
                    row.createCell(2).setCellValue(safe(resident.getEmail()));
                    row.createCell(3).setCellValue(safe(resident.getPhone()));
                    row.createCell(4).setCellValue(safe(resident.getFlatNumber()));
                    row.createCell(5).setCellValue(formatDate(resident.getCreatedAt()));
                    row.createCell(6).setCellValue(formatDate(resident.getUpdatedAt()));
                }

                autoSizeColumns(sheet, columns.length);

                workbook.write(outputStream);

                return outputStream.toByteArray();

            } catch (IOException e) {
                throw new IllegalStateException("Unable to export residents", e);
            }
        }

        public byte[] exportStaff() {

            List<Staff> staffList = staffRepository.findAll();

            try (Workbook workbook = new XSSFWorkbook();
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.createSheet("Staff");

                String[] columns = {
                        "ID", "Name", "Email", "Phone",
                        "Role", "Department", "Salary",
                        "Created At", "Updated At"
                };

                createHeader(sheet, columns, createHeaderStyle(workbook));

                int rowNum = 1;

                for (Staff staff : staffList) {

                    Row row = sheet.createRow(rowNum++);

                    row.createCell(0).setCellValue(staff.getId());
                    row.createCell(1).setCellValue(safe(staff.getName()));
                    row.createCell(2).setCellValue(safe(staff.getEmail()));
                    row.createCell(3).setCellValue(safe(staff.getPhone()));
                    row.createCell(4).setCellValue(safe(staff.getRole()));
                    row.createCell(5).setCellValue(safe(staff.getDepartment()));

                    if (staff.getSalary() != null) {
                        row.createCell(6).setCellValue(
                                staff.getSalary().doubleValue()
                        );
                    } else {
                        row.createCell(6).setCellValue("");
                    }

                    row.createCell(7).setCellValue(formatDate(staff.getCreatedAt()));
                    row.createCell(8).setCellValue(formatDate(staff.getUpdatedAt()));
                }

                autoSizeColumns(sheet, columns.length);

                workbook.write(outputStream);

                return outputStream.toByteArray();

            } catch (IOException e) {
                throw new IllegalStateException("Unable to export staff", e);
            }
        }

        private void createHeader(
                Sheet sheet,
                String[] columns,
                CellStyle headerStyle) {

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }
        }

        private CellStyle createHeaderStyle(Workbook workbook) {

            CellStyle style = workbook.createCellStyle();

            Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());

            style.setFont(font);
            style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setAlignment(HorizontalAlignment.CENTER);

            return style;
        }

        private String safe(String value) {
            return value == null ? "" : value;
        }

        private String formatDate(LocalDateTime dateTime) {
            return dateTime == null ? "" : dateTime.format(DATE_FORMAT);
        }

        private void autoSizeColumns(Sheet sheet, int columnCount) {

            for (int i = 0; i < columnCount; i++) {
                sheet.autoSizeColumn(i);
            }
        }
    }



