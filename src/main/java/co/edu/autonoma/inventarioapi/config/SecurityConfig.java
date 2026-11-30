package co.edu.autonoma.inventarioapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMINISTRADOR")
                .build();

        UserDetails auxiliar = User.withUsername("auxiliar")
                .password(encoder.encode("aux123"))
                .roles("AUXILIAR_BODEGA")
                .build();

        return new InMemoryUserDetailsManager(admin, auxiliar);
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/estado",
                                "/api/productos/**",
                                "/api/categorias/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/movimientos")
                        .hasRole("AUXILIAR_BODEGA")
                        .requestMatchers(HttpMethod.GET,
                                "/api/movimientos/**",
                                "/api/alertas/**",
                                "/api/usuarios/**").authenticated()
                        .requestMatchers(
                                "/api/productos/**",
                                "/api/categorias/**",
                                "/api/usuarios/**").hasRole("ADMINISTRADOR")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}