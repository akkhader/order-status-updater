package com.orders.updater;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.*;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusClientTest {

    private MockWebServer mockServer;
    private OrderStatusClient client;

    @BeforeEach
    void setUp() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();

        String baseUrl = mockServer.url("").toString().replaceAll("/$", "");

        AppConfig config = new AppConfig() {
            @Override public String getApiBaseUrl()             { return baseUrl; }
            @Override public String getManagerToken()           { return "test-manager-token"; }
            @Override public String getBearerToken()            { return "test-bearer-token"; }
            @Override public String getUserAgent()              { return "TEST-AGENT"; }
            @Override public String getOrderStatus()            { return "delivered"; }
            @Override public int    getConnectTimeoutSeconds()  { return 5; }
            @Override public int    getReadTimeoutSeconds()     { return 5; }
            @Override public int    getMaxRetries()             { return 1; }
            @Override public long   getDelayBetweenRequestsMs() { return 0; }
        };

        client = new OrderStatusClient(config);
    }

    @AfterEach
    void tearDown() throws IOException {
        client.shutdown();
        mockServer.shutdown();
    }

    @Test
    void successOn200() throws InterruptedException {
        mockServer.enqueue(new MockResponse().setResponseCode(200).setBody("{\"status\":\"ok\"}"));

        ApiResponse response = client.updateOrderStatus("ORD-001");

        assertTrue(response.isSuccess());
        assertEquals(200, response.getHttpStatusCode());

        RecordedRequest req = mockServer.takeRequest();
        assertTrue(req.getPath().contains("ORD-001"));
        assertTrue(req.getPath().contains("change-order-status"));
        assertEquals("Bearer test-bearer-token", req.getHeader("Authorization"));
        assertTrue(req.getBody().readUtf8().contains("delivered"));
    }

    @Test
    void failureOn404() {
        mockServer.enqueue(new MockResponse().setResponseCode(404).setBody("{\"error\":\"not found\"}"));

        ApiResponse response = client.updateOrderStatus("ORD-NOT-EXIST");

        assertFalse(response.isSuccess());
        assertEquals(404, response.getHttpStatusCode());
        assertEquals(ApiResponse.Status.FAILED, response.getStatus());
    }

    @Test
    void failureOn500() {
        // Only 1 retry configured, return 500 for both attempts
        mockServer.enqueue(new MockResponse().setResponseCode(500));
        mockServer.enqueue(new MockResponse().setResponseCode(500));

        ApiResponse response = client.updateOrderStatus("ORD-500");

        assertFalse(response.isSuccess());
    }
}
