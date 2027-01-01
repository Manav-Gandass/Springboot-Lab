package edu.sst.homerepairservicehub.dto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ErrorResponse {

    private final int status;
    private final String message;
    private final String path;
    private final Map<String, String> errors;

    public ErrorResponse(int status, String message, String path, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.path = path;
        this.errors = errors == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public static ErrorResponse of(int status, String message, String path) {
        return new ErrorResponse(status, message, path, Collections.emptyMap());
    }

    public static ErrorResponse of(int status, String message, String path, Map<String, String> errors) {
        return new ErrorResponse(status, message, path, errors);
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
