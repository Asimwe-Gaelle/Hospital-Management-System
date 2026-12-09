package com.hospital.hospital_management.service;

import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final JsonMapper jsonMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid Google authentication"
            );
            return;
        }

        String email = oidcUser.getClaimAsString("email");

        if (email == null || email.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Google account email not found"
            );
            return;
        }

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !user.isEnabled()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "User account not found or disabled"
            );
            return;
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        Map<String, Object> responseBody = new LinkedHashMap<>();

        responseBody.put("accessToken", token);
        responseBody.put("tokenType", "Bearer");
        responseBody.put("userId", user.getId());
        responseBody.put("email", user.getEmail());
        responseBody.put("firstName", user.getFirstName());
        responseBody.put("lastName", user.getLastName());
        responseBody.put("role", user.getRole().name());

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        jsonMapper.writeValue(response.getWriter(), responseBody);
    }
}
