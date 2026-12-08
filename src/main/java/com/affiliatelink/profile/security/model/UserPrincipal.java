package com.affiliatelink.profile.security.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final Long profileId;
    private final String email;
    private final String password;
    private final String role;

    public UserPrincipal(Long profileId, String email, String password, String role) {
        this.profileId = profileId;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public Long getProfileId() { return profileId; }
    public String getRole() { return role; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
}
