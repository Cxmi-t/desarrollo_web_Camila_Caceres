package cl.uchile.dcc.cc5002.Tarea4.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/estadisticas-registros", "/estadisticas-registros/**").permitAll()
                .requestMatchers("/admin-registros", "/admin-registros/**").hasRole("ADMIN_REGISTROS")
                .requestMatchers("/mensajes-log", "/mensajes-log/**").hasAnyRole("ADMIN_REGISTROS", "AUDITOR")
                .anyRequest().permitAll()
            )
            .formLogin(form -> form.permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/").permitAll());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails cc5002 = User.builder()
            .username("cc5002")
            .password(passwordEncoder.encode("examen2026-2"))
            .roles("ADMIN_REGISTROS")
            .build();

        UserDetails auditor = User.builder()
            .username("auditor")
            .password(passwordEncoder.encode("log-auditor"))
            .roles("AUDITOR")
            .build();

        return new InMemoryUserDetailsManager(cc5002, auditor);
    }
}