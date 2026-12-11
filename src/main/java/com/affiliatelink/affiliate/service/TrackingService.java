package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.clicktrack.ClickTrackRes;

public interface TrackingService {
    public ClickTrackRes enregisterClick(String code , String ip);
}
