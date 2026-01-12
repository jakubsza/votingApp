package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.request.CreateElectionRequest;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import com.szarawara.jakub.votingApp.response.ElectionResponse;

import java.util.List;

public interface ElectionService {

    ElectionResponse addNewElection(CreateElectionRequest createElectionRequest) throws Exception;
    ElectionResponse updateElection(long id, UpdateElectionRequest createElectionRequest);       //TODO: nie wiem czy to będzie ok, muszę się zastanowić, musi być jako patch
    void deleteElection(long id);
    List<ElectionResponse> getAllElections();
}
