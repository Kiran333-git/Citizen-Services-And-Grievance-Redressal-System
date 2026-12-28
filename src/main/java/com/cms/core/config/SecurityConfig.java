package com.cms.core.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Keep the setup simple while the app still has many plain HTML POST forms.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/error", "/auth/staff-login", "/citizen/**", "/css/**", "/js/**", "/webjars/**").permitAll()
                        .requestMatchers("/services/applicationForm", "/services/submitApplicationForm", "/services/documentForm",
                                "/services/uploaddocument", "/services/applicationStatus", "/services/applicationSuccess").permitAll()
                        .requestMatchers("/grievances/citizen/**", "/grievances/log", "/grievances/view").permitAll()
                        // --- START OF CHANGE BY GEMINI ---
                        // Important: Humare common shared dashboard mapping controller `/admin/dashboard` ko sabhi logged-in staff members access kar sakein, uski explicit permission declare kardi hai
                        .requestMatchers("/admin/dashboard").hasAnyRole("ADMIN", "GRIEVANCE_OFFICER", "VERIFICATION_OFFICER", "DEPARTMENT_HEAD")
                        // --- END OF CHANGE BY GEMINI ---
                        .requestMatchers("/services/verifydocument", "/services/approveDocument", "/services/rejectDocument")
                        .hasAnyRole("ADMIN", "VERIFICATION_OFFICER","DEPARTMENT_HEAD")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/analytics/**").hasAnyRole("ADMIN", "GRIEVANCE_OFFICER", "DEPARTMENT_HEAD", "VERIFICATION_OFFICER")
                        .requestMatchers("/workflow/**").hasAnyRole("ADMIN", "DEPARTMENT_HEAD")
                        .requestMatchers("/grievances/officer/**").hasAnyRole("ADMIN", "GRIEVANCE_OFFICER","DEPARTMENT_HEAD")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/staff-login")
                        .loginProcessingUrl("/auth/staff-login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(loginSuccessHandler())
                        .failureUrl("/auth/staff-login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/staff-login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionFixation(fixation -> fixation.migrateSession())
                )
                // Disable Spring Security's default Cache-Control: no-store headers so the
                // browser back/forward cache (bfcache) works and the Back button is usable.
                .headers(headers -> headers
                        .cacheControl(cacheControl -> cacheControl.disable())
                );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername("admin_root")
                .password(passwordEncoder.encode("secure123"))
                .roles("ADMIN")
                .build();

        UserDetails grievanceOfficer = User.withUsername("grievance_officer")
                .password(passwordEncoder.encode("secure321"))
                .roles("GRIEVANCE_OFFICER")
                .build();

        UserDetails verificationOfficer = User.withUsername("verify_officer")
                .password(passwordEncoder.encode("check456"))
                .roles("VERIFICATION_OFFICER")
                .build();

        UserDetails departmentHead = User.withUsername("dept_head")
                .password(passwordEncoder.encode("secure789"))
                .roles("DEPARTMENT_HEAD")
                .build();

        return new InMemoryUserDetailsManager(admin, grievanceOfficer, verificationOfficer, departmentHead);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException, ServletException {
                response.sendRedirect("/admin/dashboard");
                return;
            }
        };
    }
}
