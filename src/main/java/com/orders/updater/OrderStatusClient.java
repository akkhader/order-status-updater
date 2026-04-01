package com.orders.updater;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client that calls the change-order-status API endpoint.
 *
 * Maps directly to the curl command:
 *   PATCH /v1/managers/store/orders/{orderId}/change-order-status
 */
public class OrderStatusClient {

    private static final Logger log = LoggerFactory.getLogger(OrderStatusClient.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final AppConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OrderStatusClient(AppConfig config) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(config.getConnectTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(config.getReadTimeoutSeconds(), TimeUnit.SECONDS)
                .build();
    }

    /**
     * Updates the status for a single order. Retries up to maxRetries on transient failures.
     */
    public ApiResponse updateOrderStatus(String orderId) {
        int maxRetries = config.getMaxRetries();

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                ApiResponse response = doRequest(orderId);

                if (response.isSuccess()) {
                    return response;
                }

                // Don't retry on 4xx (client error – won't change on retry)
                int code = response.getHttpStatusCode();
                if (code >= 400 && code < 500) {
                    log.warn("Order [{}] – client error ({}), no retry.", orderId, code);
                    return response;
                }

                log.warn("Order [{}] – attempt {}/{} failed (HTTP {}). Retrying...",
                        orderId, attempt, maxRetries, code);

            } catch (IOException e) {
                log.warn("Order [{}] – attempt {}/{} threw IO exception: {}",
                        orderId, attempt, maxRetries, e.getMessage());

                if (attempt == maxRetries) {
                    return ApiResponse.builder(orderId)
                            .status(ApiResponse.Status.FAILED)
                            .errorMessage("Max retries exceeded. Last error: " + e.getMessage())
                            .build();
                }
            }

            // Exponential back-off between retries
            try {
                Thread.sleep(500L * attempt);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        return ApiResponse.builder(orderId)
                .status(ApiResponse.Status.FAILED)
                .errorMessage("Max retries (" + maxRetries + ") exhausted.")
                .build();
    }

    private ApiResponse doRequest(String orderId) throws IOException {
        String url = config.getApiBaseUrl()
                + "/v1/managers/store/orders/" + orderId + "/change-order-status";

        Map<String, String> payload = new HashMap<>();
        payload.put("order_status", config.getOrderStatus());

        String jsonBody = objectMapper.writeValueAsString(payload);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(jsonBody, JSON))
                .header("X-MANAGER-TOKEN", config.getManagerToken())
                .header("User-Agent", config.getUserAgent())
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.getBearerToken())
                .build();

        log.debug("→ POST {} | body: {}", url, jsonBody);

        try (Response response = httpClient.newCall(request).execute()) {
            int code = response.code();
            String body = response.body() != null ? response.body().string() : "";

            log.debug("← HTTP {} | body: {}", code, body);

            boolean success = code >= 200 && code < 300;
            return ApiResponse.builder(orderId)
                    .status(success ? ApiResponse.Status.SUCCESS : ApiResponse.Status.FAILED)
                    .httpStatusCode(code)
                    .responseBody(body)
                    .errorMessage(success ? "" : "HTTP " + code)
                    .build();
        }
    }

    /** Shutdown the underlying connection pool cleanly. */
    public void shutdown() {
        httpClient.dispatcher().executorService().shutdown();
        httpClient.connectionPool().evictAll();
    }
}
