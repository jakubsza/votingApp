package com.szarawara.jakub.votingApp.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szarawara.jakub.votingApp.config.JacksonTestConfig;
import com.szarawara.jakub.votingApp.entity.Role;
import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.repository.UserRepository;
import com.szarawara.jakub.votingApp.request.UserRequest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.MySQLContainer;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@Import(JacksonTestConfig.class)
class UserControllerIT {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("votingdb")
            .withUsername("root")
            .withPassword("password");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("spring.sql.init.mode", () -> "always");
        registry.add("spring.sql.init.schema-locations", () -> "classpath:schema-test.sql");
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;

    @Test
    void shouldCreateUser() throws Exception {
        UserRequest request = new UserRequest(
                "Jan",
                "Kowalski",
                "jan@test.pl",
                "password123"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("jan@test.pl"))
                .andExpect(jsonPath("$.isBlocked").value(false));

        User result = userRepository.findByEmail("jan@test.pl")
                .orElseThrow();

        assertThat(result.getFirstName()).isEqualTo("Jan");
        assertThat(result.getLastName()).isEqualTo("Kowalski");
        assertThat(result.isBlocked()).isFalse();
        assertThat(result.getRoles()).contains(Role.ROLE_VOTER);
    }

    @Test
    void shouldBlockUserAsAdmin() throws Exception {
        User user = userRepository.save(
                new User(null,
                        "Adam",
                        "Nowak",
                        "secret",
                        "adam@test.pl",
                        Set.of(Role.ROLE_VOTER),
                        false)
        );

        mockMvc.perform(patch("/api/user/block/{id}", user.getId())
                        .header("Authorization", "token-for-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isBlocked").value(true));

        User blockedUser = userRepository.findById(user.getId())
                .orElseThrow();

        assertThat(blockedUser.isBlocked()).isTrue();
    }

    @Test
    void shouldReturn403WhenBlockUserAsVoter() throws Exception {
        User user = userRepository.save(
                new User(null,
                        "Piotr",
                        "Test",
                        "secret",
                        "piotr@test.pl",
                        Set.of(Role.ROLE_VOTER),
                        false)
        );

        mockMvc.perform(patch("/api/user/block/{id}", user.getId())
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isForbidden());

        User unchangedUser = userRepository.findById(user.getId())
                .orElseThrow();

        assertThat(unchangedUser.isBlocked()).isFalse();
    }

    @Test
    void shouldReturn401WhenNoToken() throws Exception {
        mockMvc.perform(patch("/api/user/block/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn400WhenFirstNameIsEmpty() throws Exception {
        UserRequest request = new UserRequest(
                "",
                "Kowalski",
                "jan@test.pl",
                "password123"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("First name is mandatory"));
    }

    @Test
    void shouldReturn400WhenLastNameTooShort() throws Exception {
        UserRequest request = new UserRequest(
                "Jan",
                "Ko",
                "jan@test.pl",
                "password123"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Last name must be at least 3 characters long"));
    }

    @Test
    void shouldReturn400WhenEmailInvalid() throws Exception {
        UserRequest request = new UserRequest(
                "Jan",
                "Kowalski",
                "jan-test.pl",
                "password123"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid email format"));
    }

    @Test
    void shouldReturn400WhenPasswordTooShort() throws Exception {
        UserRequest request = new UserRequest(
                "Jan",
                "Kowalski",
                "jan@test.pl",
                "123"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password must be at least 5 characters long"));
    }

}