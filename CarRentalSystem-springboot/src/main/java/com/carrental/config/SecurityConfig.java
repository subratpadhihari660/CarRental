package com.carrental.config;

import com.carrental.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Public pages & static assets — mirrors the original app's freely browsable pages
                .requestMatchers(
                        "/", "/home", "/fleet", "/about", "/team", "/faq", "/terms", "/contact",
                        "/login", "/signup", "/booked", "/book",
                        "/assets/**", "/vendor/**", "/css/**", "/js/**", "/images/**", "/error"
                ).permitAll()
                // Admin panel is restricted to ROLE_ADMIN only
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Everything else (account, booking actions) requires login
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/account", false)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?loggedOut=true")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));
            // CSRF protection stays ENABLED (the original JSP app had none at all — every
            // <form> in the Thymeleaf templates carries a hidden csrf token automatically
            // via the thymeleaf-extras-springsecurity6 dialect).

        return http.build();
    }
}
