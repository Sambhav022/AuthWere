package com.sambhav.authsystem.config;

import com.sambhav.authsystem.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtFilter jwt) throws Exception {
        return http.csrf(c -> c.disable()).cors(c -> c.configurationSource(cors()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a

                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/app.js",
                                "/styles.css",
                                "/images/**",
                                "/api/auth/register",
                                "/api/auth/verify",
                                "/api/auth/login",
                                "/api/home")
                        .permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll().anyRequest()
                        .authenticated())
                .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class).build();
    }

    @Bean
    CorsConfigurationSource cors() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOriginPatterns(java.util.List.of("*"));
        c.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(java.util.List.of("*"));
        c.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }

    @Bean
    JwtFilter jwtFilter(JwtService jwt) {
        return new JwtFilter(jwt);
    }

    public static class JwtFilter extends OncePerRequestFilter {
        private final JwtService jwt;
        private final Set<String> revoked = ConcurrentHashMap.newKeySet();

        public JwtFilter(JwtService j) {
            jwt = j;
        }

        public void revoke(String t) {
            revoked.add(t);
        }

        protected void doFilterInternal(HttpServletRequest r, HttpServletResponse p, FilterChain f)
                throws ServletException, IOException {
            String h = r.getHeader("Authorization");
            if (h != null && h.startsWith("Bearer ")) {
                String t = h.substring(7);
                try {
                    if (!revoked.contains(t)) {
                        String sub = jwt.subject(t);
                        var a = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(sub,
                                null, java.util.List.of());
                        org.springframework.security.core.context.SecurityContextHolder.getContext()
                                .setAuthentication(a);
                    }
                } catch (Exception ignored) {
                }
            }
            f.doFilter(r, p);
        }
    }
}
