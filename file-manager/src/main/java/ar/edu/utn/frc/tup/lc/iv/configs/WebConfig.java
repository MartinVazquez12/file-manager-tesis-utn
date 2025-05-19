package ar.edu.utn.frc.tup.lc.iv.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * Configures global CORS settings, allowing requests from all origins,
 * methods, and headers. Credentials are also permitted.
 * Applies to all application paths.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configures CORS mappings for the application.
     * This method allows requests from all origins, all methods, and all headers,
     * and it permits credentials to be sent with the requests.
     *
     * @param registry the CORS registry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Allow CORS on all paths
                .allowedOrigins("*") // Allow all origins
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Allow these HTTP methods
                .allowedHeaders("*") // Allow all headers in requests
                .exposedHeaders("fileName", "uuid", "sha256", "mimeType", "extension");

                //.allowCredentials(true); // Allow credentials
    }
}
