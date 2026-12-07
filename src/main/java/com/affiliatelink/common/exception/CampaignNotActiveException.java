package com.affiliatelink.common.exception;

public class CampaignNotActiveException extends RuntimeException {
    public CampaignNotActiveException(String message) {
        super(message);
    }
}
