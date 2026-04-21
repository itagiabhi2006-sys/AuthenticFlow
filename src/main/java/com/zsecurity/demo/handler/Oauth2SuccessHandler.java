package com.zsecurity.demo.handler;

import com.zsecurity.demo.entity.Users;
import com.zsecurity.demo.enums.Roles;
import com.zsecurity.demo.repositories.UserRepo;
import com.zsecurity.demo.services.EmailService;
import com.zsecurity.demo.services.JwtService;
import com.zsecurity.demo.services.TempTokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class Oauth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepo repo;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TempTokenService tempTokenService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    private static final String FRONTEND_SUCCESS_URL = "http://localhost:3000/auth/success";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
        String provider = authToken.getAuthorizedClientRegistrationId();
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // Get email — GitHub may return null if email is private
        String email = oAuth2User.getAttribute("email");

        if (email == null && provider.equals("github")) {
            email = fetchGithubPrimaryEmail(authToken);
        }

        if (email == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Email not available from provider");
            return;
        }

        final String resolvedEmail = email;

        Users user = repo.findByEmail(resolvedEmail).orElseGet(() -> {

            Users newUser = null;

            if (provider.equals("google")) {
                newUser = Users.builder()
                        .email(resolvedEmail)
                        .roles(Roles.USER)
                        .firstName(oAuth2User.getAttribute("given_name"))
                        .lastName(oAuth2User.getAttribute("family_name"))
                        .imageLink(oAuth2User.getAttribute("picture"))
                        .build();
            }

            if (provider.equals("github")) {
                // "name" can be null if user hasn't set it on GitHub
                // "login" is always present (their GitHub username)
                String fullName = oAuth2User.getAttribute("name");
                String login    = oAuth2User.getAttribute("login");

                String displayName = (fullName != null && !fullName.isBlank()) ? fullName : login;

                String firstName;
                String lastName;

                if (displayName != null && displayName.contains(" ")) {
                    int idx   = displayName.indexOf(" ");
                    firstName = displayName.substring(0, idx);
                    lastName  = displayName.substring(idx + 1);
                } else {
                    firstName = displayName != null ? displayName : "";
                    lastName  = "";
                }

                newUser = Users.builder()
                        .email(resolvedEmail)
                        .roles(Roles.USER)
                        .firstName(firstName)
                        .lastName(lastName)
                        .imageLink(oAuth2User.getAttribute("avatar_url"))
                        .build();
            }

            emailService.emailGenerate(newUser);
            assert newUser != null;
            return repo.saveAndFlush(newUser);
        });

        addCookie(response, "jwtToken", jwtService.generateToken(user), 10 * 60);
        addCookie(response, "refToken", jwtService.generateRefreshToken(user), 2592000);

        String oneTimeToken = tempTokenService.createTempToken(resolvedEmail);
        response.sendRedirect(FRONTEND_SUCCESS_URL + "?token=" + oneTimeToken);
    }

    // Fetches primary verified email from GitHub API using the OAuth access token
    private String fetchGithubPrimaryEmail(OAuth2AuthenticationToken authToken) {
        try {
            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                    authToken.getAuthorizedClientRegistrationId(),
                    authToken.getName()
            );

            String accessToken = client.getAccessToken().getTokenValue();

            List<Map<String, Object>> emails = WebClient.create()
                    .get()
                    .uri("https://api.github.com/user/emails")
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Accept", "application/vnd.github+json")
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .collectList()
                    .block();

            if (emails == null) return null;

            // Prefer primary + verified email
            return emails.stream()
                    .filter(e -> Boolean.TRUE.equals(e.get("primary"))
                            && Boolean.TRUE.equals(e.get("verified")))
                    .map(e -> (String) e.get("email"))
                    .findFirst()
                    // Fallback: any verified email
                    .orElseGet(() -> emails.stream()
                            .filter(e -> Boolean.TRUE.equals(e.get("verified")))
                            .map(e -> (String) e.get("email"))
                            .findFirst()
                            .orElse(null));

        } catch (Exception e) {
            System.err.println("Failed to fetch GitHub email: " + e.getMessage());
            return null;
        }
    }

    private void addCookie(HttpServletResponse response, String name, String value, int maxAgeSeconds) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // set to true in production (HTTPS)
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);
        response.addCookie(cookie);
    }
}