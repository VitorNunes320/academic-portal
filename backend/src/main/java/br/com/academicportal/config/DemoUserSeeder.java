package br.com.academicportal.config;

import br.com.academicportal.domain.entity.AppUser;
import br.com.academicportal.domain.enums.Role;
import br.com.academicportal.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!test")
public class DemoUserSeeder implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoAccessCode;

    public DemoUserSeeder(AppUserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.demo.access-code:demo1234}") String demoAccessCode) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoAccessCode = demoAccessCode;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0 || demoAccessCode == null || demoAccessCode.isBlank()) {
            return;
        }
        String encoded = passwordEncoder.encode(demoAccessCode);
        userRepository.saveAll(List.of(
                new AppUser("Administrador", "admin@academicportal.edu.br", encoded, Role.ADMIN),
                new AppUser("Dr. Ricardo Mendes", "professor@academicportal.edu.br", encoded, Role.PROFESSOR),
                new AppUser("Ana Beatriz Oliveira", "student@academicportal.edu.br", encoded, Role.STUDENT)
        ));
    }
}
