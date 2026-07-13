package com.sevvalmetin.stock_management_api.exception;

public class BadRequestException extends BaseException {
    public BadRequestException(String message) {
        super(message);
    }
}