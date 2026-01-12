package com.szarawara.jakub.votingApp.response;

public record VoteResponse(Long id, VoteUserResponse user, VoteElectionResponse election) {
}
