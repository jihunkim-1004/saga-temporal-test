package com.example.saga.common;

import java.util.HashMap;
import java.util.Map;

/**
 * Saga Step 실행 결과
 */
public class StepResult {

    private final boolean success;
    private final String serviceName;
    private final String errorMessage;
    private final Map<String, Object> data;

    private StepResult(boolean success, String serviceName, String errorMessage, Map<String, Object> data) {
        this.success = success;
        this.serviceName = serviceName;
        this.errorMessage = errorMessage;
        this.data = data != null ? data : new HashMap<>();
    }

    public static StepResult success(String serviceName) {
        return new StepResult(true, serviceName, null, new HashMap<>());
    }

    public static StepResult success(String serviceName, Map<String, Object> data) {
        return new StepResult(true, serviceName, null, data);
    }

    public static StepResult failure(String serviceName, String errorMessage) {
        return new StepResult(false, serviceName, errorMessage, new HashMap<>());
    }

    public boolean isSuccess() {
        return success;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Map<String, Object> getData() {
        return data;
    }

    @Override
    public String toString() {
        if (success) {
            return String.format("StepResult{success=true, service='%s'}", serviceName);
        }
        return String.format("StepResult{success=false, service='%s', error='%s'}", serviceName, errorMessage);
    }
}

