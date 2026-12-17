package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.commission.CommissionReq;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Commission;
import com.affiliatelink.affiliate.model.CommissionStatus;
import com.affiliatelink.affiliate.model.Conversion;

public interface CommissionService {
    public Commission creerPourClick(Click click);

    public Commission creerPourConversion(Conversion conversion);

    public void decider(Long advertiserId , Long  commissionId , CommissionReq dission);
}
