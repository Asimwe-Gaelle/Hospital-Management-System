
package com.hospital.hospital_management.service;

import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomOAuth2Service extends OidcUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getClaimAsString("email");

        Boolean emailVerified = oidcUser.getClaim("email_verified");

        if (email == null || email.isBlank()
                || !Boolean.TRUE.equals(emailVerified)) {

            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "Google email is missing or not verified"
            );
        }

        String firstName = oidcUser.getClaimAsString("given_name");
        String lastName = oidcUser.getClaimAsString("family_name");

        if (firstName == null || firstName.isBlank()) {
            firstName = "Google";
        }

        if (lastName == null || lastName.isBlank()) {
            lastName = "User";
        }

        final String userFirstName = firstName;
        final String userLastName = lastName;

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> registerGoogleUser(
                        userFirstName,
                        userLastName,
                        email
                ));

        if (!user.isEnabled()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("account_disabled"),
                    "Your account has been disabled"
            );
        }

        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                );

        return new DefaultOidcUser(
                List.of(authority),
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "sub"
        );
    }

    private User registerGoogleUser(
            String firstName,
            String lastName,
            String email
    ) {

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(
                        UUID.randomUUID().toString()
                ))
                .phoneNumber(null)
                .role(Role.PATIENT)
                .enabled(true)
                .build();

        return userRepository.save(user);
    }
}
