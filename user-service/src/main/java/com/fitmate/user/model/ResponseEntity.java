package com.fitmate.user.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"status", "statusCode", "response", "error"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseEntity<T> {

    private String status;
    private int statusCode;
    private T response;
    private Object error;

    public String getStatus() {
        return status;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public T getResponse() {
        return response;
    }

    public Object getError() {
        return error;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public void setResponse(T response) {
        this.response = response;
    }

    public void setError(Object error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "ResponseEntity{" + "status='" + status + '\'' + ", statusCode=" + statusCode + ", response=" + response + ", error='" + error + '\'' + '}';
    }
}
