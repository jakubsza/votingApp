package com.szarawara.jakub.votingApp.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szarawara.jakub.votingApp.config.JacksonTestConfig;
import com.szarawara.jakub.votingApp.entity.*;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.exception.OperationNotAllowedException;
import com.szarawara.jakub.votingApp.repository.ElectionRepository;
import com.szarawara.jakub.votingApp.repository.VoteRepository;
import com.szarawara.jakub.votingApp.repository.UserRepository;
import com.szarawara.jakub.votingApp.repository.VotingOptionRepository;

import com.szarawara.jakub.votingApp.request.VoteRequest;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@Import(JacksonTestConfig.class)
class VotingControllerIT {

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
    ElectionRepository electionRepository;

    @Autowired
    VotingOptionRepository votingOptionRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    VoteRepository voteRepository;

    @BeforeEach
    void setup() {
        voteRepository.deleteAll();
        votingOptionRepository.deleteAll();
        electionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldVoteSuccessfully() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "voter@example.com", "pass", Set.of(Role.ROLE_VOTER), false));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 2,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option1 = votingOptionRepository.save(new VotingOption(null, "A", election));
        VotingOption option2 = votingOptionRepository.save(new VotingOption(null, "B", election));
        election.getOptions().addAll(List.of(option1, option2));
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(
                user.getId(),
                election.getId(),
                List.of(option1.getId(), option2.getId())
        );

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.userId").value(user.getId()))
                .andExpect(jsonPath("$.election.electionId").value(election.getId()))
                .andExpect(jsonPath("$.election.votingOptions[0].id").value(option1.getId()))
                .andExpect(jsonPath("$.election.votingOptions[1].id").value(option2.getId()));
    }

    @Test
    void shouldNotAllowVotingTwiceForSameElection() throws Exception {
        User user = userRepository.save(
                new User(null, "Jan", "Kowalski", "voter2@example.com",
                        "pass", Set.of(Role.ROLE_VOTER), false)
        );

        Election election = electionRepository.save(
                new Election(
                        null,
                        "Test Election",
                        new ArrayList<>(),
                        1,
                        2,
                        Instant.now().minusSeconds(3600),
                        Instant.now().plusSeconds(3600)
                )
        );

        VotingOption option1 = votingOptionRepository.save(new VotingOption(null, "A", election));
        VotingOption option2 = votingOptionRepository.save(new VotingOption(null, "B", election));
        election.getOptions().addAll(List.of(option1, option2));
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(
                user.getId(),
                election.getId(),
                List.of(option1.getId(), option2.getId())
        );

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("User already voted in this election"));
    }

    @Test
    void shouldFailVotingWithoutToken() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "voter@example.com", "pass", Set.of(Role.ROLE_VOTER), false));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 1,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option = votingOptionRepository.save(new VotingOption(null, "A", election));
        election.getOptions().add(option);
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(user.getId(), election.getId(), List.of(option.getId()));

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailVotingWithInvalidToken() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "voter@example.com", "pass", Set.of(Role.ROLE_VOTER), false));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 1,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option = votingOptionRepository.save(new VotingOption(null, "A", election));
        election.getOptions().add(option);
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(user.getId(), election.getId(), List.of(option.getId()));

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailVotingForBlockedUser() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "blocked@example.com", "pass", Set.of(Role.ROLE_VOTER), true));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 1,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option = votingOptionRepository.save(new VotingOption(null, "A", election));
        election.getOptions().add(option);
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(user.getId(), election.getId(), List.of(option.getId()));

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isForbidden())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof OperationNotAllowedException));
    }

    @Test
    void shouldFailVotingWithTooManyOptions() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "voter@example.com", "pass", Set.of(Role.ROLE_VOTER), false));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 1,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option1 = votingOptionRepository.save(new VotingOption(null, "A", election));
        VotingOption option2 = votingOptionRepository.save(new VotingOption(null, "B", election));
        election.getOptions().addAll(List.of(option1, option2));
        electionRepository.save(election);

        VoteRequest request = new VoteRequest(user.getId(), election.getId(), List.of(option1.getId(), option2.getId()));

        mockMvc.perform(post("/api/voting/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "token-for-voter"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof InvalidRequestDataException));
    }

    @Test
    void shouldGetElectionResults() throws Exception {
        User user = userRepository.save(new User(null, "Jan", "Kowalski", "voter@example.com", "pass", Set.of(Role.ROLE_VOTER), false));
        Election election = electionRepository.save(
                new Election(null, "Test Election", new ArrayList<>(), 1, 2,
                        Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600))
        );
        VotingOption option1 = votingOptionRepository.save(new VotingOption(null, "A", election));
        VotingOption option2 = votingOptionRepository.save(new VotingOption(null, "B", election));
        election.getOptions().addAll(List.of(option1, option2));
        electionRepository.save(election);

        Vote vote = new Vote();
        vote.setUser(user);
        vote.setElection(election);
        VoteOption vo1 = new VoteOption();
        vo1.setVote(vote);
        vo1.setVotingOption(option1);
        vote.getOptions().add(vo1);
        voteRepository.save(vote);

        mockMvc.perform(get("/api/voting/results/{id}", election.getId())
                        .header("Authorization", "token-for-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.electionId").value(election.getId()))
                .andExpect(jsonPath("$.results[0].option").value("A"))
                .andExpect(jsonPath("$.results[0].votes").value(1))
                .andExpect(jsonPath("$.results[1].option").value("B"))
                .andExpect(jsonPath("$.results[1].votes").value(0));
    }
}
