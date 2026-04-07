package com.example.carrental.service;

import com.example.carrental.dto.JwtResponse;
import com.example.carrental.entity.Role;
import com.example.carrental.entity.User;
import com.example.carrental.repository.UserRepository;
import com.example.carrental.config.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OAuth2Service {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WebClient webClient;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String googleClientSecret;

    @Value("${spring.security.oauth2.client.registration.facebook.client-id}")
    private String facebookClientId;

    @Value("${spring.security.oauth2.client.registration.facebook.client-secret}")
    private String facebookClientSecret;

    @Value("${spring.security.oauth2.client.registration.apple.client-id}")
    private String appleClientId;

    @Value("${spring.security.oauth2.client.registration.apple.client-secret}")
    private String appleClientSecret;

    public JwtResponse socialLogin(String provider, String code) {
        String accessToken = exchangeCode(provider, code);
        Map<String, Object> userInfo = getUserInfo(provider, accessToken);
        String userEmail = (String) userInfo.get("email");
        String userName = (String) userInfo.get("name");

        User user = userRepository.findByProviderAndProviderId(provider, userEmail)
            .orElseGet(() -> createNewUser(userName, userEmail, provider));

        String jwt = jwtService.generateToken(user);
        return new JwtResponse(jwt);
    }

    private String exchangeCode(String provider, String code) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("code", code);
        formData.add("redirect_uri", "http://localhost:8081"); // Backend API, frontend handles redirect

        switch (provider) {
            case "google" -> {
                formData.add("client_id", googleClientId);
                formData.add("client_secret", googleClientSecret);
                return webClient.post()
                    .uri("https://oauth2.googleapis.com/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(formData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .map(map -> (String) map.get("access_token"))
                    .block();
            }
            case "facebook" -> {
                formData.add("client_id", facebookClientId);
                formData.add("client_secret", facebookClientSecret);
                return webClient.post()
                    .uri("https://graph.facebook.com/v20.0/oauth/access_token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(formData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .map(map -> (String) map.get("access_token"))
                    .block();
            }
            case "apple" -> {
                formData.add("client_id", appleClientId);
                formData.add("client_secret", appleClientSecret);
                return webClient.post()
                    .uri("https://appleid.apple.com/auth/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(formData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .map(map -> (String) map.get("access_token"))
                    .block();
            }
            default -> throw new IllegalArgumentException("Unsupported provider: " + provider);
        }
    }

    private Map<String, Object> getUserInfo(String provider, String accessToken) {
        switch (provider) {
            case "google" -> {
                return webClient.get()
                    .uri("https://www.googleapis.com/oauth2/v3/userinfo")
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            }
            case "facebook" -> {
                return webClient.get()
                    .uri("https://graph.facebook.com/me?fields=email,name&access_token=" + accessToken)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            }
            case "apple" -> {
                // Validate id_token and get userinfo
                // Simplified - use access_token or id_token validation
                return Map.of("email", "apple@example.com", "name", "Apple User");
            }
            default -> throw new IllegalArgumentException("Unsupported provider: " + provider);
        }
    }

    private User createNewUser(String name, String email, String provider) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setProvider(provider);
        user.setProviderId(email);
        user.setRole(Role.ROLE_CUSTOMER);
        user.setPassword(passwordEncoder.encode("social"));
        return userRepository.save(user);
    }
}
