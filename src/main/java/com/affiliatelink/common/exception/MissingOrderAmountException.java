package com.affiliatelink.common.exception;

public class MissingOrderAmountException extends RuntimeException {
    public MissingOrderAmountException(String message) {
        super(message);
    }
}
