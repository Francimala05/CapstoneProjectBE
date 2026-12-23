package PizzaPazza.PizzaPazzaSecurity.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//PERMETTE L'ACCESSO CORS
@Configuration
public class CustomCorsConfigurationSource {
    @Value("${FRONTEND_URL:http://localhost:5173}")
    private String frontendUrl;

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.addAllowedOrigin(frontendUrl);
        corsConfig.addAllowedOrigin("https://pizzapazzadimalafronteleandro.vercel.app");
        corsConfig.addAllowedOrigin("https://pizzapazzadimalafronte.vercel.app");
        corsConfig.addAllowedOrigin("https://capstone-project-fe-three.vercel.app");
        corsConfig.addAllowedOrigin("http://localhost:5173");
        corsConfig.addAllowedOrigin("http://localhost:8080");
        corsConfig.addAllowedMethod("*");
        corsConfig.addAllowedMethod("*");
        corsConfig.addAllowedHeader("*");
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        return source;
    }
}
