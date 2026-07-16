package com.example.milkstore.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {


    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;



    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }



    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }





    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {


        http

        .csrf(csrf -> csrf.disable())


        .sessionManagement(session ->
            session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))


        .authorizeHttpRequests(auth -> auth



            // Swagger
            .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**")
            .permitAll()



            // Authentication
            .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login")
            .permitAll()



            // Admin Login
            .requestMatchers("/api/admin/login")
            .permitAll()



            // Products GET public
            .requestMatchers(
                    HttpMethod.GET,
                    "/api/products/**")
            .permitAll()



            // Products ADMIN only
            .requestMatchers(
                    HttpMethod.POST,
                    "/api/products")
            .hasRole("ADMIN")


            .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/**")
            .hasRole("ADMIN")


            .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/**")
            .hasRole("ADMIN")
            
            .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/users/**")
            .hasRole("ADMIN")




            // ==========================
            // USERS LIST - ADMIN ONLY
            // ==========================
            .requestMatchers("/api/users")
            .hasRole("ADMIN")




            // Admin APIs
            .requestMatchers("/api/admin/**")
            .hasRole("ADMIN")




            // User APIs
            .requestMatchers(
                    "/api/add-money",
                    "/api/buy",
                    "/api/wallet")
            .hasAnyRole("USER","ADMIN")



            // Other APIs
            .anyRequest()
            .authenticated()

        )



        // Custom 403 message
        .exceptionHandling(exception ->

            exception.accessDeniedHandler(
                (request, response, accessDeniedException) -> {

                    response.setStatus(403);
                    response.setContentType("text/plain");

                    response.getWriter()
                    .write(
                    "You are no longer allowed for access"
                    );

                }
            )

        )



        .httpBasic(httpBasic ->
                httpBasic.disable())

        .formLogin(form ->
                form.disable());



        // JWT Filter
        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);



        return http.build();
    }

}