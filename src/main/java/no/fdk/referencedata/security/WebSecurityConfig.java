package no.fdk.referencedata.security;

import no.fdk.referencedata.ApplicationSettings;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Configuration
public class WebSecurityConfig {

    private final ApplicationSettings applicationSettings;

    @Value("${application.cors.originPatterns}")
    List<String> corsOriginPatterns;

    @Autowired
    public WebSecurityConfig(ApplicationSettings applicationSettings) {
        this.applicationSettings = applicationSettings;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        final APIKeyAuthFilter filter = new APIKeyAuthFilter("X-API-KEY");
        filter.setAuthenticationManager(authentication -> {
            String principal = (String) authentication.getPrincipal();
            if (StringUtils.isEmpty(principal) || !MessageDigest.isEqual(
                    principal.getBytes(StandardCharsets.UTF_8),
                    applicationSettings.getApiKey().getBytes(StandardCharsets.UTF_8))) {
                throw new BadCredentialsException("The API key was not found or not the expected value.");
            }
            authentication.setAuthenticated(true);
            return authentication;
        });

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement((sessionConfig) -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors((cors) -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowCredentials(false);
                    config.setAllowedHeaders(List.of("*"));
                    config.setMaxAge(3600L);
                    config.setAllowedOriginPatterns(corsOriginPatterns);
                    config.setAllowedMethods(List.of("GET", "POST", "OPTIONS", "DELETE", "PUT"));

                    return config;
                }))
                .addFilter(filter)
                .authorizeHttpRequests((authorize) ->
                    authorize.requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/eu/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/iana/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/geonorge/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/digdir/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/los/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/mobility/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/ssb/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/geonames/**").authenticated()
                        .anyRequest().permitAll()
                );
        return http.build();
    }

}
