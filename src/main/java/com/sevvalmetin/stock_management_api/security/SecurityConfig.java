package com.sevvalmetin.stock_management_api.security;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/users/login", "/users/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/categories/all", "/categories/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/products/all", "/products/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/prices/active/{productId}").permitAll()
                        //--------------------------------------------------------------------

                        //ADMIN
                        .requestMatchers("/buyings/**").hasRole("ADMIN")
                        .requestMatchers("/stocks/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/products/add").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/products/update/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/products/delete/{id}").hasRole("ADMIN")
                        .requestMatchers("/prices/add", "/prices/update/{id}", "/prices/delete/{id}", "/prices/history/{productId}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/users/*/role").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/users/all").hasRole("ADMIN")
                        //--------------------------------------------------------------------

                        .requestMatchers(HttpMethod.POST, "/lookups/add").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/lookups/update/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/lookups/delete/{id}").hasRole("ADMIN")

                        //--------------------------------------------------------------------

                        .requestMatchers("/addresses/**").authenticated()
                        .requestMatchers("/orders/**").authenticated()
                        .requestMatchers("/users/update/{id}", "/users/updatePassword/{id}", "/users/delete/{id}").authenticated()

                        .requestMatchers(HttpMethod.GET, "/lookups/**").authenticated()

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}