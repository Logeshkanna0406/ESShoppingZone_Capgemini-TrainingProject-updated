package com.eshoppingzone.web.security;

import com.eshoppingzone.web.client.ProfileWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final ProfileWebClient profileWebClient;

    public OAuth2LoginSuccessHandler(ProfileWebClient profileWebClient) {
        this.profileWebClient = profileWebClient;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oauth2User.getAttributes();

        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String login = (String) attributes.get("login");
        String avatarUrl = (String) attributes.get("avatar_url");

        if (email == null) {
            email = login + "@github.user";
        }

        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("email", email);
            payload.put("name", name != null ? name : login);
            payload.put("username", login);
            payload.put("avatarUrl", avatarUrl);

            AuthResponseDto authResponse = profileWebClient.oauthVerify(payload);
            HttpSession session = request.getSession(true);
            CurrentUser.set(session, authResponse);

            getRedirectStrategy().sendRedirect(request, response, "/home");
        } catch (Exception e) {
            log.error("OAuth2 user provisioning failed", e);
            getRedirectStrategy().sendRedirect(request, response, "/login?error=oauth_failed");
        }
    }
}
