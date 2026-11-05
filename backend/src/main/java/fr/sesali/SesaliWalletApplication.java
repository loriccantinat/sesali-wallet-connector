package fr.sesali;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class SesaliWalletApplication {

    public static void main(String[] args) {
        SpringApplication.run(SesaliWalletApplication.class, args);
    }

    // configuration du CORS pour permettre les requêtes depuis le front-end
    // provenant de l'URL du front-end (http://localhost:5173) et 
    // de permettre les méthodes GET, POST et OPTIONS pour toutes les routes 
    // commençant par /api/
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                        .allowedMethods("GET", "POST", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
