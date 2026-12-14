
package com.exam.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import java.util.function.Supplier;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        CookieCsrfTokenRepository csrfRepository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(
                    new SpaCsrfTokenRequestHandler()
                )
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .authorizeHttpRequests(auth -> auth

                // Public CSRF token endpoint
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf"
                ).permitAll()

                // Public registration and login endpoints
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/students/register",
                    "/api/students/login",
                    "/api/admin/login"
                ).permitAll()

                // Administrator-only endpoints
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // Student analytics - student access only
                .requestMatchers("/api/student/**")
                    .hasRole("STUDENT")

                // Only administrators can view all students
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/students"
                ).hasRole("ADMIN")

                // Student examination attempts
                .requestMatchers("/api/attempts/**")
                    .hasRole("STUDENT")

                // Only administrators can create examinations
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/exams"
                ).hasRole("ADMIN")

                // Only administrators can change exam schedules
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/exams/**"
                ).hasRole("ADMIN")

                // Students and administrators can view examinations
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/exams/**"
                ).hasAnyRole("STUDENT", "ADMIN")

                // Only administrators can add questions
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/questions"
                ).hasRole("ADMIN")

                // Students and administrators can view questions
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/questions/**"
                ).hasAnyRole("STUDENT", "ADMIN")

                // All other API endpoints require authentication
                .requestMatchers("/api/**")
                    .authenticated()

                // Non-API routes
                .anyRequest().permitAll()
            );

        return http.build();
    }

    // Supports CSRF tokens in React applications using cookies.
    private static final class SpaCsrfTokenRequestHandler
            implements CsrfTokenRequestHandler {

        private final CsrfTokenRequestAttributeHandler plainHandler =
                new CsrfTokenRequestAttributeHandler();

        private final XorCsrfTokenRequestAttributeHandler xorHandler =
                new XorCsrfTokenRequestAttributeHandler();

        @Override
        public void handle(
                HttpServletRequest request,
                HttpServletResponse response,
                Supplier<CsrfToken> csrfToken) {

            xorHandler.handle(request, response, csrfToken);

            // Force token generation so the CSRF cookie is created.
            csrfToken.get();
        }

        @Override
        public String resolveCsrfTokenValue(
                HttpServletRequest request,
                CsrfToken csrfToken) {

            String headerValue =
                    request.getHeader(csrfToken.getHeaderName());

            if (headerValue != null) {
                return plainHandler.resolveCsrfTokenValue(
                        request,
                        csrfToken
                );
            }

            return xorHandler.resolveCsrfTokenValue(
                    request,
                    csrfToken
            );
        }
    }
}
