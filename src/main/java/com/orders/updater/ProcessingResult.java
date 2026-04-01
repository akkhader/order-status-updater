package com.orders.updater;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregates results from processing all orders and provides a formatted summary.
 */
public class ProcessingResult {

    private final List<ApiResponse> responses = new ArrayList<>();

    public void add(ApiResponse response) {
        responses.add(response);
    }

    public List<ApiResponse> getAll() {
        return Collections.unmodifiableList(responses);
    }

    public long getSuccessCount() {
        return responses.stream().filter(ApiResponse::isSuccess).count();
    }

    public long getFailedCount() {
        return responses.stream()
                .filter(r -> r.getStatus() == ApiResponse.Status.FAILED).count();
    }

    public long getSkippedCount() {
        return responses.stream()
                .filter(r -> r.getStatus() == ApiResponse.Status.SKIPPED).count();
    }

    public int getTotal() {
        return responses.size();
    }

    public List<ApiResponse> getFailedResponses() {
        return responses.stream()
                .filter(r -> r.getStatus() == ApiResponse.Status.FAILED)
                .collect(java.util.stream.Collectors.toList());
    }

    public String getSummary() {
        return String.format(
                "\n==============================\n" +
                "  PROCESSING SUMMARY\n" +
                "==============================\n" +
                "  Total processed : %d\n" +
                "  Successful       : %d\n" +
                "  Failed           : %d\n" +
                "  Skipped          : %d\n" +
                "==============================",
                getTotal(), getSuccessCount(), getFailedCount(), getSkippedCount()
        );
    }
}
