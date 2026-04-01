package com.orders.updater;

/**
 * Represents the result of a single API call for one order ID.
 */
public class ApiResponse {

    public enum Status { SUCCESS, FAILED, SKIPPED }

    private final String orderId;
    private final Status status;
    private final int httpStatusCode;
    private final String responseBody;
    private final String errorMessage;

    private ApiResponse(Builder builder) {
        this.orderId       = builder.orderId;
        this.status        = builder.status;
        this.httpStatusCode = builder.httpStatusCode;
        this.responseBody  = builder.responseBody;
        this.errorMessage  = builder.errorMessage;
    }

    public String getOrderId()       { return orderId; }
    public Status getStatus()        { return status; }
    public int    getHttpStatusCode(){ return httpStatusCode; }
    public String getResponseBody()  { return responseBody; }
    public String getErrorMessage()  { return errorMessage; }
    public boolean isSuccess()       { return status == Status.SUCCESS; }

    @Override
    public String toString() {
        return String.format("ApiResponse{orderId='%s', status=%s, httpCode=%d, error='%s'}",
                orderId, status, httpStatusCode, errorMessage);
    }

    // ---- Builder ----

    public static Builder builder(String orderId) {
        return new Builder(orderId);
    }

    public static class Builder {
        private final String orderId;
        private Status status = Status.FAILED;
        private int httpStatusCode = 0;
        private String responseBody = "";
        private String errorMessage = "";

        public Builder(String orderId)             { this.orderId = orderId; }
        public Builder status(Status s)            { this.status = s; return this; }
        public Builder httpStatusCode(int code)    { this.httpStatusCode = code; return this; }
        public Builder responseBody(String body)   { this.responseBody = body; return this; }
        public Builder errorMessage(String msg)    { this.errorMessage = msg; return this; }
        public ApiResponse build()                 { return new ApiResponse(this); }
    }
}
