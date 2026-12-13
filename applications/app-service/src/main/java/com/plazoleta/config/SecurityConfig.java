package com.plazoleta.config;

import com.plazoleta.api.config.JwtAccessDeniedHandler;
import com.plazoleta.api.config.JwtAuthenticationEntryPoint;
import com.plazoleta.model.user.RolesEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/**", "/swagger-ui/**", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants").hasAuthority(RolesEnum.ROLE_CLIENT.name())
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/*/dishes").hasAuthority(RolesEnum.ROLE_CLIENT.name())
                        .requestMatchers(HttpMethod.POST, "/api/v1/orders").hasAuthority(RolesEnum.ROLE_CLIENT.name())
                        .requestMatchers(HttpMethod.GET, "/api/v1/orders").hasAuthority(RolesEnum.ROLE_EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/assign").hasAuthority(RolesEnum.ROLE_EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/ready").hasAuthority(RolesEnum.ROLE_EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/deliver").hasAuthority(RolesEnum.ROLE_EMPLOYEE.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/cancel").hasAuthority(RolesEnum.ROLE_CLIENT.name())
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/*/efficiency").hasAuthority(RolesEnum.ROLE_OWNER.name())
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurants").hasAuthority(RolesEnum.ROLE_ADMIN.name())
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/*/employees").hasAuthority(RolesEnum.ROLE_OWNER.name())
                        .requestMatchers(HttpMethod.POST, "/api/v1/dishes").hasAuthority(RolesEnum.ROLE_OWNER.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/dishes/**").hasAuthority(RolesEnum.ROLE_OWNER.name())
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .oauth2ResourceServer(oauth -> oauth
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    JwtDecoder jwtDecoder(@Value("${jwt.secret}") String base64Secret) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Secret);
        SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
