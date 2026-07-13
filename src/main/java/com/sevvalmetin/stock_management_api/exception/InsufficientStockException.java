package com.sevvalmetin.stock_management_api.exception;

public class InsufficientStockException extends BaseException {
    public InsufficientStockException(String message) {
        super(message);
    }
}