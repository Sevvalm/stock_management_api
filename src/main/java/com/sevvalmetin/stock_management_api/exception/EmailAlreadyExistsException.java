package com.sevvalmetin.stock_management_api.exception;

public class EmailAlreadyExistsException extends BaseException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}