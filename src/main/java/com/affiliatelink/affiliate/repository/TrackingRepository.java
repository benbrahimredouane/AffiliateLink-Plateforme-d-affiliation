package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Click;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackingRepository extends JpaRepository<Click,String > {

}
