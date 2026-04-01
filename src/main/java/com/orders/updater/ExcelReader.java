package com.orders.updater;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    private static final Logger log = LoggerFactory.getLogger(ExcelReader.class);
    private final AppConfig config;

    public ExcelReader(AppConfig config) {
        this.config = config;
    }

    public List<String> readOrderIds() throws IOException {
        List<String> orderIds = new ArrayList<>();
        String filePath = config.getExcelFilePath();
        log.info("Reading CSV file: {}", filePath);

        List<String> lines = Files.readAllLines(Path.of(filePath));
        int startRow = config.getStartRowIndex();   // 1 = skip header
        int colIndex = config.getOrderIdColumnIndex(); // 0 = first column

        for (int i = startRow; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;

            String[] columns = line.split(",");
            if (colIndex >= columns.length) continue;

            String orderId = columns[colIndex].trim().replace("\"", "");
            if (!orderId.isEmpty()) {
                orderIds.add(orderId);
                log.debug("Row {}: orderId = {}", i + 1, orderId);
            }
        }

        log.info("Total order IDs read: {}", orderIds.size());
        return orderIds;
    }
}