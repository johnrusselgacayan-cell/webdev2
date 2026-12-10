package com.acel.webdev2.config;

import com.acel.webdev2.dto.ErrorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.security.reader.username:}") String readerUsername,
            @Value("${app.security.reader.password:}") String readerPassword,
            @Value("${app.security.manager.username:}") String managerUsername,
            @Value("${app.security.manager.password:}") String managerPassword) {
        validateAccount(readerUsername, readerPassword, "APP_READER_USERNAME", "APP_READER_PASSWORD");
        validateAccount(managerUsername, managerPassword, "APP_MANAGER_USERNAME", "APP_MANAGER_PASSWORD");
        if (readerUsername.equalsIgnoreCase(managerUsername)) {
            throw new IllegalStateException("Reader and manager usernames must be different.");
        }

        UserDetails reader = User.withUsername(readerUsername)
                .password(passwordEncoder.encode(readerPassword))
                .roles("READER")
                .build();
        UserDetails manager = User.withUsername(managerUsername)
                .password(passwordEncoder.encode(managerPassword))
                .roles("MANAGER")
                .build();
        return new InMemoryUserDetailsManager(reader, manager);
    }

    @Bean
    AuthenticationEntryPoint apiAuthenticationEntryPoint(ObjectMapper objectMapper) {
        return (request, response, exception) -> writeError(
                objectMapper, response, HttpStatus.UNAUTHORIZED,
                "Authentication required. Sign in to continue.");
    }

    @Bean
    AccessDeniedHandler apiAccessDeniedHandler(ObjectMapper objectMapper) {
        return (request, response, exception) -> {
            String message = exception instanceof CsrfException
                    ? "Missing or invalid CSRF token."
                    : "Forbidden: your role cannot perform this action.";
            writeError(objectMapper, response, HttpStatus.FORBIDDEN, message);
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationEntryPoint apiAuthenticationEntryPoint,
            AccessDeniedHandler apiAccessDeniedHandler,
            ObjectMapper objectMapper) throws Exception {
        RequestMatcher apiRequests = request -> request.getRequestURI()
                .substring(request.getContextPath().length())
                .startsWith("/api/");
        LoginUrlAuthenticationEntryPoint loginPageEntryPoint =
                new LoginUrlAuthenticationEntryPoint("/login.html");
        AuthenticationEntryPoint apiOrBrowserEntryPoint = (request, response, exception) -> {
            if (apiRequests.matches(request)) {
                apiAuthenticationEntryPoint.commence(request, response, exception);
            } else {
                loginPageEntryPoint.commence(request, response, exception);
            }
        };

        http
                .csrf(Customizer.withDefaults())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(apiOrBrowserEntryPoint)
                        .accessDeniedHandler(apiAccessDeniedHandler))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/login.html", "/css/**", "/js/**", "/favicon.ico",
                                "/api/auth/csrf", "/api/auth/login",
                                "/api/health/live", "/api/health/ready").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/api/toolshare", "/api/toolshare/**",
                                "/api/tasks", "/api/tasks/**")
                        .hasAnyRole("READER", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/tasks/new").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/tasks", "/tasks/**")
                        .hasAnyRole("READER", "MANAGER")
                        .requestMatchers(HttpMethod.POST,
                                "/api/toolshare", "/api/toolshare/**",
                                "/api/tasks", "/api/tasks/**", "/tasks")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/toolshare/**", "/api/tasks/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/toolshare/**", "/api/tasks/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/toolshare/**", "/api/tasks", "/api/tasks/**")
                        .hasRole("MANAGER")
                        .requestMatchers("/", "/index.html").authenticated()
                        .anyRequest().denyAll())
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/api/auth/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            response.setStatus(HttpStatus.OK.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setHeader("Cache-Control", "no-store");
                            objectMapper.writeValue(response.getOutputStream(),
                                    new MessageResponse("Signed in."));
                        })
                        .failureHandler((request, response, exception) -> writeError(
                                objectMapper, response, HttpStatus.UNAUTHORIZED,
                                "Invalid username or password."))
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value())))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED));

        return http.build();
    }

    private static void validateAccount(
            String username, String password, String usernameVariable, String passwordVariable) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalStateException(
                    "Configure " + usernameVariable + " and " + passwordVariable
                            + " in the local environment before starting the application.");
        }
        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (passwordBytes < 12 || passwordBytes > 72) {
            throw new IllegalStateException(
                    passwordVariable + " must contain 12 to 72 UTF-8 bytes for BCrypt.");
        }
    }

    private static void writeError(
            ObjectMapper objectMapper,
            jakarta.servlet.http.HttpServletResponse response,
            HttpStatus status,
            String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Cache-Control", "no-store");
        objectMapper.writeValue(response.getOutputStream(),
                new ErrorResponse(status.value(), message, null));
    }

    private record MessageResponse(String message) {
    }
}
