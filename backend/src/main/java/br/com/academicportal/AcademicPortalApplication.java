package br.com.academicportal;

import br.com.academicportal.config.JwtProperties;
import br.com.academicportal.config.UploadProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({UploadProperties.class, JwtProperties.class})
public class AcademicPortalApplication {
    public static void main(String[] args) {
        SpringApplication.run(AcademicPortalApplication.class, args);
    }
}
