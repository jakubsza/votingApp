package com.szarawara.jakub.votingApp.request;

import java.util.List;

public record VoteRequest(
        Long userId,
        Long electionId,
        List<Long> votingOptionIds
) {}
