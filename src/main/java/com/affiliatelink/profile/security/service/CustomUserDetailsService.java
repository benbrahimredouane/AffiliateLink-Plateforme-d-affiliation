package com.affiliatelink.profile.security.service;

import com.affiliatelink.profile.ProfileApi;
import com.affiliatelink.profile.ProfileAuthData;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.security.model.UserPrincipal;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final ProfileApi profileApi;

    public CustomUserDetailsService(ProfileApi profileApi) {
        this.profileApi = profileApi;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        ProfileAuthData profile = profileApi.findForAuthentication(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

        if (profile.status() != Status.ACTIVE) {
            throw new DisabledException("Account is not active");
        }

        return new UserPrincipal(profile.id(), profile.email(), profile.password(), profile.role());
    }
}
