package com.affiliatelink.profile.security.service;

import com.affiliatelink.common.exception.InvalidRefreshTokenException;
import com.affiliatelink.profile.ProfileApi;
import com.affiliatelink.profile.security.dto.AuthResponse;
import com.affiliatelink.profile.security.model.RefreshToken;
import com.affiliatelink.profile.security.model.UserPrincipal;
import com.affiliatelink.profile.security.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CustomUserDetailsService userDetailsService;
    private final ProfileApi profileApi;
    private final long refreshExpirationMs;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenRepository refreshTokenRepository,
            CustomUserDetailsService userDetailsService,
            ProfileApi profileApi,
            @Value("${security.jwt.refresh-expiration-ms}") long refreshExpirationMs
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userDetailsService = userDetailsService;
        this.profileApi = profileApi;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public AuthResponse login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        return createTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        String tokenHash = hashToken(rawRefreshToken);
        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        if (!storedToken.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        String email = profileApi.findEmailById(storedToken.getProfileId())
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        UserPrincipal user = (UserPrincipal) userDetailsService.loadUserByUsername(email);

        storedToken.revoke();
        return createTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(hashToken(rawRefreshToken))
                .ifPresent(RefreshToken::revoke);
    }

    private AuthResponse createTokens(UserPrincipal user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = generateRefreshToken();

        refreshTokenRepository.save(new RefreshToken(
                user.getProfileId(),
                hashToken(refreshToken),
                LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000)
        ));

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds()
        );
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not process refresh token");
        }
    }
}
