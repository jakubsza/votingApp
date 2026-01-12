package com.szarawara.jakub.votingApp.response;

import java.util.List;

public record ElectionResultResponse(
        Long electionId,
        String electionName,
        long totalVotes,
        List<ElectionOptionResult> results
) {}
