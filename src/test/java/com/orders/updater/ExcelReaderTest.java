package com.orders.updater;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelReaderTest {

    @TempDir
    Path tempDir;

    private File createExcel(String[][] data) throws IOException {
        File file = tempDir.resolve("test-orders.xlsx").toFile();
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Orders");
            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < data[r].length; c++) {
                    row.createCell(c).setCellValue(data[r][c]);
                }
            }
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        }
        return file;
    }

    private AppConfig configFor(String filePath) {
        // Minimal config using system properties to override
        System.setProperty("EXCEL_FILE_PATH_TEST", filePath);
        return new AppConfig() {
            @Override public String getExcelFilePath()      { return filePath; }
            @Override public int    getOrderIdColumnIndex() { return 0; }
            @Override public int    getStartRowIndex()      { return 1; }
        };
    }

    @Test
    void readsOrderIdsSkippingHeader() throws IOException {
        File excel = createExcel(new String[][]{
                {"Order ID", "Customer"},
                {"ORD-001",  "Alice"},
                {"ORD-002",  "Bob"},
                {"ORD-003",  "Carol"},
        });

        ExcelReader reader = new ExcelReader(configFor(excel.getAbsolutePath()));
        List<String> ids = reader.readOrderIds();

        assertEquals(3, ids.size());
        assertEquals("ORD-001", ids.get(0));
        assertEquals("ORD-002", ids.get(1));
        assertEquals("ORD-003", ids.get(2));
    }

    @Test
    void ignoresBlankRows() throws IOException {
        File excel = createExcel(new String[][]{
                {"Order ID"},
                {"ORD-001"},
                {""},          // blank – should be skipped
                {"ORD-003"},
        });

        ExcelReader reader = new ExcelReader(configFor(excel.getAbsolutePath()));
        List<String> ids = reader.readOrderIds();

        assertEquals(2, ids.size());
        assertFalse(ids.contains(""));
    }

    @Test
    void returnsEmptyListForHeaderOnly() throws IOException {
        File excel = createExcel(new String[][]{
                {"Order ID"},
        });

        ExcelReader reader = new ExcelReader(configFor(excel.getAbsolutePath()));
        List<String> ids = reader.readOrderIds();

        assertTrue(ids.isEmpty());
    }
}
