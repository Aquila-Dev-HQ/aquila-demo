package dev.aquilacms.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * The host's OWN security. No securityMatcher, default order: it is the "catch-all" chain that comes after the CMS
 * chain (which claims only /cms/**). The host's UserDetailsService below is also the host's own; the CMS never uses it.
 */
@Configuration
public class SiteSecurityConfig {

    @Bean
    SecurityFilterChain siteSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/notes").authenticated()
                .anyRequest().permitAll());
        http.httpBasic(Customizer.withDefaults());
        // This site's API is called by scripts, not browsers with cookies, so CSRF is off for /api/**.
        http.csrf(csrf -> csrf.ignoringRequestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/api/**")));
        return http.build();
    }

    @Bean
    UserDetailsService siteUsers() {
        return new InMemoryUserDetailsManager(User.withUsername("site")
                .password("{noop}sitepass") // demo only
                .roles("SITE")
                .build());
    }
}
