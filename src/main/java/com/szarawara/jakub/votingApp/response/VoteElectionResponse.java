package com.szarawara.jakub.votingApp.response;

import java.util.List;

public record VoteElectionResponse(Long electionId, String electionName, List<VoteVotingOptionResponse> votingOptions) {
}
