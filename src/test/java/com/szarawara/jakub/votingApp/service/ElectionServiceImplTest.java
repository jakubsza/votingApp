package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Election;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.repository.ElectionRepository;
import com.szarawara.jakub.votingApp.request.CreateElectionRequest;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import com.szarawara.jakub.votingApp.response.ElectionResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ElectionServiceImplTest {

    @Mock
    private ElectionRepository electionRepository;

    @InjectMocks
    private ElectionServiceImpl electionService;

    @Test
    void shouldThrowWhenMinChoicesGreaterThanMaxChoices() {
        CreateElectionRequest request = new CreateElectionRequest(
                "Test",
                List.of("A", "B"),
                3,
                1,
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        assertThatThrownBy(() -> electionService.addNewElection(request))
                .isInstanceOf(InvalidRequestDataException.class)
                .hasMessage("minChoices cannot be greater than maxChoices");
    }

    @Test
    void shouldThrowWhenStartDateAfterEndDate() {
        Instant now = Instant.now();

        CreateElectionRequest request = new CreateElectionRequest(
                "Test",
                List.of("A"),
                1,
                1,
                now.plusSeconds(3600),
                now
        );

        assertThatThrownBy(() -> electionService.addNewElection(request))
                .isInstanceOf(InvalidRequestDataException.class)
                .hasMessage("End date should be after start date");
    }

    @Test
    void shouldThrowWhenElectionNotFoundOnUpdate() {
        when(electionRepository.findById(1L)).thenReturn(Optional.empty());

        UpdateElectionRequest request = new UpdateElectionRequest(
                "New name",
                List.of("A"),
                1,
                1,
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        assertThatThrownBy(() -> electionService.updateElection(1L, request))
                .isInstanceOf(EntityNotFoundAppException.class)
                .hasMessage("Election not found");
    }

    @Test
    void shouldThrowWhenElectionNotFoundOnDelete() {
        when(electionRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> electionService.deleteElection(1L))
                .isInstanceOf(EntityNotFoundAppException.class)
                .hasMessage("Election not found");
    }

    @Test
    void shouldReturnAllElections() {
        Election election = new Election();
        election.setId(1L);
        election.setName("Test");

        when(electionRepository.findAll()).thenReturn(List.of(election));

        List<ElectionResponse> result = electionService.getAllElections();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Test");
    }
}
