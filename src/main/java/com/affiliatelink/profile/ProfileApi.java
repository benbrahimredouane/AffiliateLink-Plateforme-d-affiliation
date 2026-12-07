package com.affiliatelink.profile;

import java.util.Optional;

public interface ProfileApi {

    boolean isProfileAdvertiserActive(Long advertiserId);

    Optional<ProfileAuthData> findForAuthentication(String email);

    Optional<String> findEmailById(Long profileId);

    public boolean estPublisherActive(Long PublisherId);
}
