package com.szarawara.jakub.votingApp.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szarawara.jakub.votingApp.config.JacksonTestConfig;
import com.szarawara.jakub.votingApp.entity.Election;
import com.szarawara.jakub.votingApp.entity.VotingOption;
import com.szarawara.jakub.votingApp.repository.ElectionRepository;
import com.szarawara.jakub.votingApp.request.CreateElectionRequest;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@Import(JacksonTestConfig.class)
class ElectionControllerIT {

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
    ElectionRepository electionRepository;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        electionRepository.deleteAll();
    }

    @Test
    void shouldCreateElection() throws Exception {
        Instant start = Instant.now().plusSeconds(3600);
        Instant end = start.plusSeconds(7200);

        CreateElectionRequest request = new CreateElectionRequest(
                "Wybory zarządu",
                List.of("Jan", "Anna"),
                1,
                2,
                start,
                end
        );

        mockMvc.perform(post("/api/election/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                .header("Authorization", "token-for-admin"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Wybory zarządu"))
                .andExpect(jsonPath("$.options").isArray())
                .andExpect(jsonPath("$.options[0]").value("Jan"))
                .andExpect(jsonPath("$.minChoices").value(1))
                .andExpect(jsonPath("$.maxChoices").value(2));

        List<Election> elections = electionRepository.findAll();
        assertThat(elections).hasSize(1);

        Election election = elections.get(0);
        assertThat(election.getName()).isEqualTo("Wybory zarządu");
        assertThat(election.getMinChoices()).isEqualTo(1);
        assertThat(election.getMaxChoices()).isEqualTo(2);
        assertThat(election.getOptions())
                .extracting(VotingOption::getOptionLabel)
                .containsExactlyInAnyOrder("Jan", "Anna");
    }

    @Test
    void shouldFailWhenEndBeforeStart() throws Exception {
        Instant start = Instant.now().plusSeconds(3600);
        Instant end = start.minusSeconds(60);

        CreateElectionRequest request = new CreateElectionRequest(
                "Złe wybory",
                List.of("A"),
                1,
                1,
                start,
                end
        );

        mockMvc.perform(post("/api/election/add")
                        .header("Authorization", "token-for-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void shouldUpdateElection() throws Exception {
        Instant start = Instant.now().plusSeconds(3600);
        Instant end = start.plusSeconds(7200);

        Election election = electionRepository.save(
                new Election(
                        null,
                        "Stare wybory",
                        List.of(),
                        1,
                        1,
                        start,
                        end
                )
        );

        Instant newStart = Instant.now().plusSeconds(7200);
        Instant newEnd = newStart.plusSeconds(3600);

        UpdateElectionRequest request = new UpdateElectionRequest(
                "Nowe wybory",
                List.of("A", "B", "C"),
                1,
                3,
                newStart,
                newEnd
        );

        mockMvc.perform(patch("/api/election/update/{id}", election.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                .header("Authorization", "token-for-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nowe wybory"))
                .andExpect(jsonPath("$.options[0]").value("A"))
                .andExpect(jsonPath("$.options[1]").value("B"))
                .andExpect(jsonPath("$.options[2]").value("C"))
                .andExpect(jsonPath("$.maxChoices").value(3));

        Election updated = electionRepository.findById(election.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Nowe wybory");
        assertThat(updated.getMinChoices()).isEqualTo(1);
        assertThat(updated.getMaxChoices()).isEqualTo(3);
        assertThat(updated.getOptions())
                .extracting(VotingOption::getOptionLabel)
                .containsExactlyInAnyOrder("A", "B", "C");
        assertThat(updated.getStartAt().getEpochSecond()).isEqualTo(newStart.getEpochSecond());
        assertThat(updated.getEndAt().getEpochSecond()).isEqualTo(newEnd.getEpochSecond());
    }

    @Test
    void shouldDeleteElection() throws Exception {
        Instant start = Instant.now().plusSeconds(3600);
        Instant end = start.plusSeconds(7200);

        Election election = electionRepository.save(
                new Election(
                        null,
                        "Do usunięcia",
                        List.of(),
                        1,
                        1,
                        start,
                        end
                )
        );

        mockMvc.perform(delete("/api/election/delete/{id}", election.getId())
                .header("Authorization", "token-for-admin"))
                .andExpect(status().isNoContent());

        assertThat(electionRepository.existsById(election.getId())).isFalse();
    }


    @Test
    void shouldReturnAllElections() throws Exception {
        Instant start1 = Instant.now().plusSeconds(3600);
        Instant end1 = start1.plusSeconds(7200);
        Instant start2 = Instant.now();
        Instant end2 = start1.plusSeconds(3600);

        electionRepository.saveAll(List.of(
                new Election(null, "E1", List.of(), 1, 1, start1, end1),
                new Election(null, "E2", List.of(), 1, 2, start2, end2)
        ));

        mockMvc.perform(get("/api/election/getAll")
                .header("Authorization", "token-for-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").isNotEmpty())
                .andExpect(jsonPath("$[1].name").isNotEmpty());
    }
}
