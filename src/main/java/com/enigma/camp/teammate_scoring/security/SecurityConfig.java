package com.enigma.camp.teammate_scoring.security;

//import com.enigma.camp.teammate_scoring.Util.CompositeUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthFilter jwtAuthFilter;
    private final AdminDetailsService adminDetailsService;
    private final UserDetailsServiceImpl userDetailsService;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

        @Bean
        public AuthenticationPrincipalArgumentResolver authenticationPrincipalArgumentResolver() {// no usage
            return new AuthenticationPrincipalArgumentResolver();
        }

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {// no usage
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                    // Public endpoints
                            .requestMatchers("/api/auth/**").permitAll()
                            .requestMatchers(HttpMethod.POST, "/api/users/register").permitAll() // Tambahkan ini

                    // User endpoints
                            .requestMatchers(HttpMethod.PUT, "/api/users/**").hasRole("USER")
                            .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("USER")
                            .requestMatchers(HttpMethod.GET, "/api/users/**").hasAnyRole("USER", "ADMIN")

                    // Admin endpoints
                            .requestMatchers("/api/admin/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")

                    // Mobil endpoints
                            .requestMatchers(HttpMethod.GET, "/api/mobil", "/api/mobil/**").hasAnyRole("ADMIN", "USER")
                            .requestMatchers(HttpMethod.POST, "/api/mobil").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/mobil/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/mobil/**").hasRole("ADMIN")

                    // Pemesanan endpoints
                        .requestMatchers(HttpMethod.POST, "/api/pemesanan_rental").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/pemesanan_rental/users/**").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/pemesanan_rental/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/pemesanan_rental/**").hasRole("USER")
                        .requestMatchers(HttpMethod.DELETE, "/api/pemesanan_rental/**").hasRole("ADMIN")

                    // Pembayaran endpoints
                        .requestMatchers(HttpMethod.POST, "/api/pembayaran").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pembayaran").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pembayaran/**").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.PATCH, "/api/pembayaran/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/pembayaran/**").hasRole("ADMIN")

                    // Riwayat endpoints
                        .requestMatchers(HttpMethod.GET, "/api/laporan-rental").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/laporan-rental/users/**").hasRole("USER")

                            .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(customAccessDeniedHandler)
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json");
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.getWriter().write(
                                    "{\"status\":\"error\",\"errorCode\":\"UNAUTHORIZED\",\"message\":\"Full authentication is required\"}"
                            );
                        })
                )
                .sessionManagement(sess -> sess
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(username -> {
            try {
                return adminDetailsService.loadUserByUsername(username);
            } catch (UsernameNotFoundException e) {
                return userDetailsService.loadUserByUsername(username);
            }
        });
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
// note: program ini diupdate saat menambahkan fitur get user by id
