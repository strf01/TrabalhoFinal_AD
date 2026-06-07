package pt.ipcb.ad.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();

        // Permite o teu Frontend
        corsConfig.setAllowedOrigins(Arrays.asList("http://localhost:8090"));

        // Permite todos os métodos (GET, POST, PUT, DELETE...)
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // Permite todos os cabeçalhos
        corsConfig.addAllowedHeader("*");

        // Permite credenciais (cookies/auth headers) se necessário
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig); // Aplica a todas as rotas

        return new CorsWebFilter(source);
    }
}