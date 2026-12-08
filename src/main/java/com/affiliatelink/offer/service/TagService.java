package com.affiliatelink.offer.service;

import com.affiliatelink.offer.model.Tag;

import java.util.Set;

public interface TagService {
    public Set<Tag> resolve(Set<String> names);
}
