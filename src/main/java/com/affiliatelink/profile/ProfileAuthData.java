package com.affiliatelink.profile;

import com.affiliatelink.profile.model.Status;

public record ProfileAuthData(
        Long id,
        String email,
        String password,
        Status status,
        String role
) {
}
