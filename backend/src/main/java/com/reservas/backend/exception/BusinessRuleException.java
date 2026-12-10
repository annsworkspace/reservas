package com.reservas.backend.exception;

// 400: the request is well-formed but breaks a business rule (e.g. inactive recurso)
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}