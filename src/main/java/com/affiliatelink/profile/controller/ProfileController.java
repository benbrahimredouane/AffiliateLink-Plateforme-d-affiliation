package com.affiliatelink.profile.controller;

import com.affiliatelink.profile.ProfileAuthData;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.security.model.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProfileController {
    @GetMapping("/me")
    public ProfileAuthData me(@AuthenticationPrincipal UserPrincipal auth){
        return new ProfileAuthData(
                auth.getProfileId(),
                auth.getUsername(),
                auth.getPassword(),
                Status.ACTIVE,
                auth.getRole()
        );

    }
}
