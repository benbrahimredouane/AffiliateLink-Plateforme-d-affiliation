package com.affiliatelink.common.exception;

public class CommissionAlreadyHandledException extends RuntimeException {
    public CommissionAlreadyHandledException(String message) {
        super(message);
    }
}
