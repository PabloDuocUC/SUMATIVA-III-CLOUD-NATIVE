package cl.duoc.tickets.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // jwks_uri de Azure AD (https://login.microsoftonline.com/{tenantId}/discovery/v2.0/keys)
    @Value("${azure.b2c.jwk-set-uri}")
    private String jwkSetUri;

    // issuer de Azure AD (https://login.microsoftonline.com/{tenantId}/v2.0)
    @Value("${azure.b2c.issuer}")
    private String issuer;

    // Application (client) ID de la app registrada en Azure AD
    @Value("${azure.b2c.audience}")
    private String audience;

    // Claim con el rol del usuario (roles de aplicacion: "roles")
    @Value("${azure.b2c.role-claim}")
    private String roleClaim;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Rol cliente: solo descargar tickets
                .requestMatchers(HttpMethod.GET, "/api/tickets/usuario/*/descarga", "/api/tickets/evento/*/descarga")
                    .hasAuthority("cliente")
                // Rol admin: resto de los endpoints
                .requestMatchers("/api/**").hasAuthority("admin")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())))
            ;
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        OAuth2TokenValidator<Jwt> conIssuer = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> conAudience = token -> {
            List<String> aud = token.getAudience();
            if (audience == null || audience.isBlank() || (aud != null && aud.contains(audience))) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Audience no valida", null));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(conIssuer, conAudience));
        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::rolesDesdeClaim);
        return converter;
    }

    // Convierte el claim de rol (ej: "roles": ["admin"]) en authorities de Spring.
    // Acepta el claim como lista (roles de aplicacion de Azure AD) o como texto.
    private Collection<GrantedAuthority> rolesDesdeClaim(Jwt jwt) {
        Object valor = jwt.getClaims().get(roleClaim);
        List<String> roles = new ArrayList<>();
        if (valor instanceof Collection<?> lista) {
            lista.forEach(r -> roles.add(String.valueOf(r)));
        } else if (valor != null) {
            roles.add(valor.toString());
        }
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String rol : roles) {
            if (!rol.isBlank()) {
                authorities.add(new SimpleGrantedAuthority(rol.trim().toLowerCase()));
            }
        }
        return authorities;
    }
}
