package com.studycafe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /** CORS cho frontend Vite dev server trên các cổng local mặc định. */
  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of(
        "http://localhost:5173",
        "http://localhost:5174",
        "http://127.0.0.1:5173",
        "http://127.0.0.1:5174"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwt) throws Exception {
    return http
        .csrf(c -> c.disable())
        .cors(c -> c.configurationSource(corsConfigurationSource()))
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(a -> a
            .requestMatchers(
                "/api/v1/auth/**",
                "/swagger-ui/**",
                "/api-docs/**",
                "/v3/api-docs/**",
                "/actuator/health")
            .permitAll()
            // Chi nhánh / khu / bàn: khách xem danh sách bàn để đặt chỗ
            .requestMatchers(HttpMethod.GET, "/api/v1/branches", "/api/v1/branches/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/areas", "/api/v1/areas/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/floors", "/api/v1/floors/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/tables", "/api/v1/tables/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/floors", "/api/v1/floors/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.PUT, "/api/v1/floors/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/branches", "/api/v1/branches/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.PUT, "/api/v1/branches/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/areas", "/api/v1/areas/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.PUT, "/api/v1/areas/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/api/v1/areas/**")
            .hasAnyRole("ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/tables", "/api/v1/tables/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.PUT, "/api/v1/tables/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.PATCH, "/api/v1/tables/**")
            .hasAnyRole("MANAGER", "ADMIN")
            // POS cần đọc menu
            .requestMatchers(HttpMethod.GET, "/api/v1/menu/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/combos", "/api/v1/combos/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers("/api/v1/menu/**")
            .hasAnyRole("MANAGER", "ADMIN")
            // Đặt bàn. Hết hạn hàng loạt chỉ dành cho quầy.
            .requestMatchers(HttpMethod.POST, "/api/v1/bookings/expire")
            .hasAnyRole("STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/bookings", "/api/v1/bookings/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/bookings", "/api/v1/bookings/**")
            .hasAnyRole("CUSTOMER", "STAFF", "MANAGER", "ADMIN")
            // Vận hành quầy
            .requestMatchers("/api/v1/visits/**", "/api/v1/orders/**", "/api/v1/payments/**", "/api/v1/operations/**")
            .hasAnyRole("STAFF", "MANAGER", "ADMIN")
            .requestMatchers("/api/v1/dashboard/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers("/api/v1/inventory/**")
            .hasAnyRole("MANAGER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/members/me")
            .authenticated()
            .requestMatchers("/api/v1/members/**")
            .hasAnyRole("STAFF", "MANAGER", "ADMIN")
            .requestMatchers("/api/v1/users/**", "/api/v1/audit/**")
            .hasRole("ADMIN")
            .anyRequest()
            .authenticated())
        .build();
  }
}
