package ci.globux.pieces.config;

import jakarta.faces.webapp.FacesServlet;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Active la réception de fichiers (multipart) sur le FacesServlet, nécessaire au composant p:fileUpload.
 * Les limites viennent de spring.servlet.multipart (application.yml).
 */
@Configuration
public class TeleversementConfig {

    @Bean
    public static BeanPostProcessor multipartFacesServlet(ObjectProvider<MultipartConfigElement> configuration) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String nom) {
                if (bean instanceof ServletRegistrationBean<?> enregistrement
                        && enregistrement.getServlet() instanceof FacesServlet
                        && enregistrement.getMultipartConfig() == null) {
                    enregistrement.setMultipartConfig(configuration.getIfAvailable(
                            () -> new MultipartConfigElement("", 2_097_152L, 3_145_728L, 0)));
                }
                return bean;
            }
        };
    }
}
