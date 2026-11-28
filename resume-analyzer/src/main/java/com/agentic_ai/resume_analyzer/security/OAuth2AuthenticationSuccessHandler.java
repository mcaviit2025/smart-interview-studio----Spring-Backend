package com.agentic_ai.resume_analyzer.security;

import com.agentic_ai.resume_analyzer.config.AppProperties;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final AppProperties appProperties;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String googleId = oAuth2User.getAttribute("sub");
        String avatarUrl = oAuth2User.getAttribute("picture");

        User user = userRepository.findByEmail(email)
                .map(existing -> {
                    if (existing.getProvider() == User.AuthProvider.LOCAL) {
                        existing.setGoogleId(googleId);
                        existing.setProvider(User.AuthProvider.GOOGLE);
                    }
                    if (avatarUrl != null) {
                        existing.setAvatarUrl(avatarUrl);
                    }
                    return userRepository.save(existing);
                })
                .orElseGet(() -> userRepository.save(User.builder()
                        .email(email)
                        .name(name != null ? name : "User")
                        .googleId(googleId)
                        .provider(User.AuthProvider.GOOGLE)
                        .avatarUrl(avatarUrl)
                        .role(User.Role.USER)
                        .active(true)
                        .build()));

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        String redirectUri = UriComponentsBuilder
                .fromUriString(appProperties.getFrontendUrl() + "/oauth2/callback")
                .queryParam("token", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUri);
    }
}
