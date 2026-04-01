package com.orders.updater;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Application configuration loaded from application.properties.
 * Sensitive values (tokens, passwords) should be passed as environment variables.
 */
public class AppConfig {

    private static final String CONFIG_FILE = "application.properties";

    private final String apiBaseUrl;
    private final String managerToken;
    private final String bearerToken;
    private final String userAgent;
    private final String orderStatus;
    private final String excelFilePath;
    private final int orderIdColumnIndex;   // 0-based column index in Excel
    private final int startRowIndex;        // 0-based row index (skip header)
    private final int connectTimeoutSeconds;
    private final int readTimeoutSeconds;
    private final long delayBetweenRequestsMs;
    private final int maxRetries;

    public AppConfig() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + CONFIG_FILE, e);
        }

        // Allow environment variable overrides for sensitive config
        this.apiBaseUrl       = env("API_BASE_URL",     props.getProperty("api.base.url", "https://api-ss-sssssss"));
        this.managerToken     = env("MANAGER_TOKEN",    props.getProperty("api.manager.token", ""));
        this.bearerToken      = env("BEARER_TOKEN",     props.getProperty("api.bearer.token", ""));
        this.userAgent        = props.getProperty("api.user.agent",  "AJEX-BE");
        this.orderStatus      = props.getProperty("order.status",    "delivered");
        this.excelFilePath    = env("EXCEL_FILE_PATH",  props.getProperty("excel.file.path", "orders.xlsx"));
        this.orderIdColumnIndex   = Integer.parseInt(props.getProperty("excel.order.id.column", "0"));
        this.startRowIndex        = Integer.parseInt(props.getProperty("excel.start.row",        "1"));
        this.connectTimeoutSeconds = Integer.parseInt(props.getProperty("http.connect.timeout.seconds", "10"));
        this.readTimeoutSeconds    = Integer.parseInt(props.getProperty("http.read.timeout.seconds",    "30"));
        this.delayBetweenRequestsMs = Long.parseLong(props.getProperty("processing.delay.ms",          "200"));
        this.maxRetries            = Integer.parseInt(props.getProperty("processing.max.retries",       "3"));
    }

    /** Return env variable if set, else fall back to the provided default. */
    private String env(String envKey, String defaultValue) {
        String val = System.getenv(envKey);
        return (val != null && !val.isBlank()) ? val : defaultValue;
    }

    // ---- Getters ----

    public String getApiBaseUrl()             { return apiBaseUrl; }
    public String getManagerToken()           { return managerToken; }
    public String getBearerToken()            { return bearerToken; }
    public String getUserAgent()              { return userAgent; }
    public String getOrderStatus()            { return orderStatus; }
    public String getExcelFilePath()          { return excelFilePath; }
    public int    getOrderIdColumnIndex()     { return orderIdColumnIndex; }
    public int    getStartRowIndex()          { return startRowIndex; }
    public int    getConnectTimeoutSeconds()  { return connectTimeoutSeconds; }
    public int    getReadTimeoutSeconds()     { return readTimeoutSeconds; }
    public long   getDelayBetweenRequestsMs() { return delayBetweenRequestsMs; }
    public int    getMaxRetries()             { return maxRetries; }
}
