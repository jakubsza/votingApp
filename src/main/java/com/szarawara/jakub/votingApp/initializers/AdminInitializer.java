package com.szarawara.jakub.votingApp.initializers;

import com.szarawara.jakub.votingApp.entity.Role;
import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.firstname}")
    private String firstName;

    @Value("${app.admin.lastname}")
    private String lastName;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.findByEmail(username).isPresent()) {
            return;
        }

        User admin = new User();
        admin.setFirstName(firstName);
        admin.setLastName(lastName);
        admin.setEmail(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRoles(Set.of(Role.ROLE_ADMIN, Role.ROLE_VOTER));
        admin.setBlocked(false);

        userRepository.save(admin);
    }
}
