package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Election;
import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.entity.Vote;
import com.szarawara.jakub.votingApp.entity.VotingOption;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.exception.OperationNotAllowedException;
import com.szarawara.jakub.votingApp.exception.VoteAlreadyExistsException;
import com.szarawara.jakub.votingApp.repository.*;
import com.szarawara.jakub.votingApp.request.VoteRequest;
import com.szarawara.jakub.votingApp.response.VoteResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VotingServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ElectionRepository electionRepository;
    @Mock
    private VotingOptionRepository votingOptionRepository;
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private VoteOptionRepository voteOptionRepository;

    @InjectMocks
    private VotingServiceImpl votingService;

    @Test
    void shouldThrowWhenUserAlreadyVoted() {
        User user = new User();
        user.setId(1L);

        Election election = new Election();
        election.setId(2L);
        election.setMinChoices(1);
        election.setMaxChoices(2);
        election.setStartAt(Instant.now().minusSeconds(60));
        election.setEndAt(Instant.now().plusSeconds(60));

        VoteRequest request = new VoteRequest(1L, 2L, List.of(10L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(electionRepository.findById(2L)).thenReturn(Optional.of(election));
        when(voteRepository.existsByUserIdAndElectionId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> votingService.vote(request))
                .isInstanceOf(VoteAlreadyExistsException.class)
                .hasMessage("User already voted in this election");
    }

    @Test
    void shouldThrowWhenElectionNotActive() {
        User user = new User();
        user.setId(1L);

        Election election = new Election();
        election.setId(2L);
        election.setStartAt(Instant.now().plusSeconds(3600));
        election.setEndAt(Instant.now().plusSeconds(7200));

        VoteRequest request = new VoteRequest(1L, 2L, List.of(10L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(electionRepository.findById(2L)).thenReturn(Optional.of(election));

        assertThatThrownBy(() -> votingService.vote(request))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Election is not active");
    }

    @Test
    void shouldThrowWhenInvalidNumberOfOptions() {
        User user = new User();
        user.setId(1L);

        Election election = new Election();
        election.setId(2L);
        election.setMinChoices(2);
        election.setMaxChoices(3);
        election.setStartAt(Instant.now().minusSeconds(60));
        election.setEndAt(Instant.now().plusSeconds(60));

        VoteRequest request = new VoteRequest(1L, 2L, List.of(10L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(electionRepository.findById(2L)).thenReturn(Optional.of(election));
        when(voteRepository.existsByUserIdAndElectionId(1L, 2L)).thenReturn(false);

        assertThatThrownBy(() -> votingService.vote(request))
                .isInstanceOf(InvalidRequestDataException.class)
                .hasMessage("Invalid number of selected options");
    }

    @Test
    void shouldVoteSuccessfully() {
        User user = new User();
        user.setId(1L);
        user.setBlocked(false);

        Election election = new Election();
        election.setId(2L);
        election.setMinChoices(1);
        election.setMaxChoices(2);
        election.setStartAt(Instant.now().minusSeconds(60));
        election.setEndAt(Instant.now().plusSeconds(60));

        VotingOption option = new VotingOption();
        option.setId(10L);
        option.setElection(election);

        election.setOptions(List.of(option));

        VoteRequest request = new VoteRequest(1L, 2L, List.of(10L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(electionRepository.findById(2L)).thenReturn(Optional.of(election));
        when(voteRepository.existsByUserIdAndElectionId(1L, 2L)).thenReturn(false);
        when(votingOptionRepository.findAllByIdIn(List.of(10L)))
                .thenReturn(List.of(option));
        when(voteRepository.save(any(Vote.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        VoteResponse response = votingService.vote(request);

        assertThat(response.user().userId()).isEqualTo(1L);
        assertThat(response.election().electionId()).isEqualTo(2L);
        assertThat(response.election().votingOptions()).hasSize(1);
    }

    @Test
    void shouldThrowWhenElectionNotFoundInResults() {
        when(electionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> votingService.calculateResults(99L))
                .isInstanceOf(EntityNotFoundAppException.class)
                .hasMessage("Election not found");
    }
}
