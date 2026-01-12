package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.request.VoteRequest;
import com.szarawara.jakub.votingApp.response.ElectionResultResponse;
import com.szarawara.jakub.votingApp.response.VoteResponse;

public interface VotingService {

    VoteResponse vote(VoteRequest request);
    ElectionResultResponse calculateResults(Long electionId);

}
