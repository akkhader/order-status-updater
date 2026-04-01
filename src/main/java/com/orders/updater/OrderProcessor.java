package com.orders.updater;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Orchestrates reading order IDs from Excel and sending API requests.
 */
public class OrderProcessor {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessor.class);

    private final AppConfig config;
    private final ExcelReader excelReader;
    private final OrderStatusClient apiClient;

    public OrderProcessor(AppConfig config) {
        this.config      = config;
        this.excelReader = new ExcelReader(config);
        this.apiClient   = new OrderStatusClient(config);
    }

    /**
     * Reads order IDs from Excel and processes each one sequentially.
     * A configurable delay is applied between requests to avoid rate-limiting.
     */
    public ProcessingResult process() throws IOException {
        List<String> orderIds = excelReader.readOrderIds();

        if (orderIds.isEmpty()) {
            log.warn("No order IDs found in the Excel file. Nothing to process.");
            return new ProcessingResult();
        }

        ProcessingResult result = new ProcessingResult();
        long delay = config.getDelayBetweenRequestsMs();
        int total  = orderIds.size();

        log.info("Starting to process {} order(s) with {}ms delay between requests.", total, delay);

        for (int i = 0; i < total; i++) {
            String orderId = orderIds.get(i);
            log.info("[{}/{}] Processing orderId: {}", i + 1, total, orderId);

            ApiResponse response = apiClient.updateOrderStatus(orderId);
            result.add(response);

            if (response.isSuccess()) {
                log.info("[{}/{}] ✓ SUCCESS – orderId: {} (HTTP {})",
                        i + 1, total, orderId, response.getHttpStatusCode());
            } else {
                log.error("[{}/{}] ✗ FAILED  – orderId: {} | reason: {}",
                        i + 1, total, orderId, response.getErrorMessage());
            }

            // Rate-limit guard: pause between requests (skip after last one)
            if (delay > 0 && i < total - 1) {
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Processing interrupted.");
                    break;
                }
            }
        }

        // Log failed orders for easy follow-up
        List<ApiResponse> failed = result.getFailedResponses();
        if (!failed.isEmpty()) {
            log.warn("--- Failed Order IDs ---");
            failed.forEach(r -> log.warn("  orderId: {} | error: {}", r.getOrderId(), r.getErrorMessage()));
        }

        log.info(result.getSummary());
        return result;
    }

    public void shutdown() {
        apiClient.shutdown();
    }
}
