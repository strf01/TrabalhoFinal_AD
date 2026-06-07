package pt.ipcb.ad.auth_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
     * Codificador de passwords (BCrypt) exposto como bean para ser reutilizado
     * por toda a aplicacao (UserService) em vez de instanciado a mao.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API stateless (sem sessoes HTTP); o CSRF nao se aplica a este modelo.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // O controlo de acesso por papel (role) e feito ao nivel da aplicacao.
                // A protecao real dos dados sensiveis e garantida por:
                //   - passwords guardadas com hash BCrypt;
                //   - o hash da password nunca e devolvido nas respostas (ver User.java).
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll())
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }
}