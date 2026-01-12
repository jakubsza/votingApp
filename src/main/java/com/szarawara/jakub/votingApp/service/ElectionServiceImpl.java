package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Election;
import com.szarawara.jakub.votingApp.entity.VotingOption;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.mapper.ElectionMapper;
import com.szarawara.jakub.votingApp.repository.ElectionRepository;
import com.szarawara.jakub.votingApp.request.CreateElectionRequest;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import com.szarawara.jakub.votingApp.response.ElectionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ElectionServiceImpl implements ElectionService{

    private final ElectionRepository electionRepository;

    public ElectionServiceImpl(ElectionRepository electionRepository) {
        this.electionRepository = electionRepository;
    }

    @Override
    @Transactional
    public ElectionResponse addNewElection(CreateElectionRequest createElectionRequest) throws Exception {
        if (createElectionRequest.minChoices() > createElectionRequest.maxChoices()) {
            throw new InvalidRequestDataException("minChoices cannot be greater than maxChoices");
        }
        Election election = buildRepoElectionForCreation(createElectionRequest);
        Election savedElection = electionRepository.save(election);
        return ElectionMapper.mapToElectionResponse(savedElection);
    }

    @Override
    @Transactional
    public ElectionResponse updateElection(long id, UpdateElectionRequest updateElectionRequest) {
        Election election = electionRepository.findById(id).orElseThrow(() -> new EntityNotFoundAppException("Election not found"));

        election.applyPatch(updateElectionRequest);

        return ElectionMapper.mapToElectionResponse(election);
    }

    @Override
    @Transactional
    public void deleteElection(long id) {
        if (!electionRepository.existsById(id)) {
            throw new EntityNotFoundAppException("Election not found");
        }
        electionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public List<ElectionResponse> getAllElections() {
        return electionRepository.findAll().stream()
                .map(ElectionMapper::mapToElectionResponse)
                .toList();
    }

    private Election buildRepoElectionForCreation(CreateElectionRequest createElectionRequest) throws Exception {
        Election election = new Election();
        election.setName(createElectionRequest.name());
        election.setMinChoices(createElectionRequest.minChoices());
        election.setMaxChoices(createElectionRequest.maxChoices());

        if(!createElectionRequest.startAt().isBefore(createElectionRequest.endAt())) {
            throw new InvalidRequestDataException("End date should be after start date");
        }

        election.setStartAt(createElectionRequest.startAt());
        election.setEndAt(createElectionRequest.endAt());

        List<VotingOption> options = createElectionRequest.options().stream()
                .map(opt -> new VotingOption(null, opt, election)).toList();

        election.setOptions(options);

        return election;
    }
}
