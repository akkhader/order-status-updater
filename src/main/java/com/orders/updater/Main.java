package com.orders.updater;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the Order Status Updater.
 *
 * Usage:
 *   java -jar order-status-updater.jar
 *
 * Override config via environment variables:
 *   EXCEL_FILE_PATH  – path to the Excel file (default: orders.xlsx)
 *   BEARER_TOKEN     – JWT bearer token
 *   MANAGER_TOKEN    – X-MANAGER-TOKEN header value
 *   API_BASE_URL     – base URL of the API
 *
 * Or edit src/main/resources/application.properties before building.
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("=== Order Status Updater – starting ===");

        OrderProcessor processor = null;
        int exitCode = 0;

        try {
            AppConfig config = new AppConfig();
            processor = new OrderProcessor(config);

            ProcessingResult result = processor.process();

            if (result.getFailedCount() > 0) {
                log.warn("{} order(s) failed. Check logs above for details.", result.getFailedCount());
                exitCode = 1;   // non-zero exit so CI/CD pipelines can detect failures
            }

        } catch (Exception e) {
            log.error("Fatal error during processing: {}", e.getMessage(), e);
            exitCode = 2;

        } finally {
            if (processor != null) {
                processor.shutdown();
            }
        }

        log.info("=== Order Status Updater – finished (exit code: {}) ===", exitCode);
        System.exit(exitCode);
    }
}
