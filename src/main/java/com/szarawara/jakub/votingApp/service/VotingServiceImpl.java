package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.*;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.exception.OperationNotAllowedException;
import com.szarawara.jakub.votingApp.exception.VoteAlreadyExistsException;
import com.szarawara.jakub.votingApp.repository.*;
import com.szarawara.jakub.votingApp.request.VoteRequest;
import com.szarawara.jakub.votingApp.response.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VotingServiceImpl implements VotingService{
    private final UserRepository userRepository;
    private final ElectionRepository electionRepository;
    private final VotingOptionRepository votingOptionRepository;
    private final VoteRepository voteRepository;
    private final VoteOptionRepository voteOptionRepository;


    public VotingServiceImpl(UserRepository userRepository, ElectionRepository electionRepository, VotingOptionRepository votingOptionRepository, VoteRepository voteRepository, VoteOptionRepository voteOptionRepository) {
        this.userRepository = userRepository;
        this.electionRepository = electionRepository;
        this.votingOptionRepository = votingOptionRepository;
        this.voteRepository = voteRepository;
        this.voteOptionRepository = voteOptionRepository;
    }

    @Transactional
    @Override
    public VoteResponse vote(VoteRequest request) {
        User user = getUser(request);

        Election election = getElection(request);

        userValidation(user, election);
        validateVotingLimits(request, election);

        List<VotingOption> options = getVotingOptions(request, election);

        Vote vote = createVote(user, election, options);

        Vote savedVotes = voteRepository.save(vote);

        return mapToVoteResponse(savedVotes);
    }

    @Transactional(readOnly = true)
    @Override
    public ElectionResultResponse calculateResults(Long electionId) {

        Result result = getVotingResults(electionId);

        List<ElectionOptionResult> results = calculateElectionResultsByOption(result);

        return new ElectionResultResponse(
                result.election().getId(),
                result.election().getName(),
                result.totalVotes(),
                results
        );
    }

    private List<ElectionOptionResult> calculateElectionResultsByOption(Result result) {
        return result.election().getOptions().stream()
                .map(option -> {
                    long votes = result.votesPerOption().getOrDefault(option.getId(), 0L);

                    double percentage = result.totalVotes() == 0
                            ? 0.0
                            : (votes * 100.0) / result.totalVotes();

                    return new ElectionOptionResult(
                            option.getId(),
                            option.getOptionLabel(),
                            votes,
                            round(percentage)
                    );
                })
                .toList();
    }

    private Result getVotingResults(Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new EntityNotFoundAppException("Election not found"));

        long totalVotes = voteOptionRepository.countAllVotes(electionId);

        Map<Long, Long> votesPerOption = voteOptionRepository.countVotesPerOption(electionId)
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));
        return new Result(election, totalVotes, votesPerOption);
    }

    private record Result(Election election, long totalVotes, Map<Long, Long> votesPerOption) {
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private VoteResponse mapToVoteResponse(Vote vote) {
        List<VoteVotingOptionResponse> votingOptionResponses = vote.getElection().getOptions()
                .stream()
                .map(option -> new VoteVotingOptionResponse(option.getId(), option.getOptionLabel()))
                .toList();

        VoteUserResponse voteUserResponse = new VoteUserResponse(vote.getUser().getId(), vote.getUser().getEmail());
        VoteElectionResponse voteElectionResponse = new VoteElectionResponse(vote.getElection().getId(), vote.getElection().getName(), votingOptionResponses);
        return new VoteResponse(vote.getId(), voteUserResponse, voteElectionResponse);
    }

    private Vote createVote(User user, Election election, List<VotingOption> options) {
        Vote vote = new Vote();
        vote.setUser(user);
        vote.setElection(election);

        List<VoteOption> voteOptions = options.stream()
                .map(option -> {
                    VoteOption vo = new VoteOption();
                    vo.setVote(vote);
                    vo.setVotingOption(option);
                    return vo;
                })
                .toList();

        vote.getOptions().addAll(voteOptions);
        return vote;
    }

    private List<VotingOption> getVotingOptions(VoteRequest request, Election election) {
        List<VotingOption> options =
                votingOptionRepository.findAllByIdIn(request.votingOptionIds());

        validateVotingOptions(request, election, options);

        return options;
    }

    private void validateVotingOptions(VoteRequest request, Election election, List<VotingOption> options) {
        if (options.size() != request.votingOptionIds().size()) {
            throw new InvalidRequestDataException("Some voting options do not exist");
        }

        boolean invalidOption = options.stream()
                .anyMatch(o -> !o.getElection().getId().equals(election.getId()));

        if (invalidOption) {
            throw new InvalidRequestDataException("Option does not belong to this election");
        }
    }

    private void validateVotingLimits(VoteRequest request, Election election) {
        int count = request.votingOptionIds().size();
        if (count < election.getMinChoices() || count > election.getMaxChoices()) {
            throw new InvalidRequestDataException("Invalid number of selected options");
        }
    }

    private void userValidation(User user, Election election) {
        if (voteRepository.existsByUserIdAndElectionId(user.getId(), election.getId())) {
            throw new VoteAlreadyExistsException("User already voted in this election");
        }
    }

    private Election getElection(VoteRequest request) {
        Election election = electionRepository.findById(request.electionId())
                .orElseThrow(() -> new EntityNotFoundAppException("Election not found"));

        Instant now = Instant.now();
        if (now.isBefore(election.getStartAt()) || now.isAfter(election.getEndAt())) {
            throw new OperationNotAllowedException("Election is not active");
        }
        return election;
    }

    private User getUser(VoteRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundAppException("User not found"));

        if (user.isBlocked()) {
            throw new OperationNotAllowedException("User is blocked");
        }
        return user;
    }
}