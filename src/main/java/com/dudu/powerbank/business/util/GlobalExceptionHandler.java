package com.dudu.powerbank.business.util;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    public static ResponseEntity<?> getResponseEntity(MethodArgumentTypeMismatchException ex) {
        String paramName = ex.getName();
        String expectedType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        String invalidValue = ex.getValue() != null ? ex.getValue().toString() : "null";

        Map<String, String> error = new HashMap<>();
        error.put("Error", String.format("The '%s' parameter must be of type %s. Value received: '%s'", paramName, expectedType, invalidValue));
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
