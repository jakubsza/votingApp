package com.szarawara.jakub.votingApp.response;

public record ElectionOptionResult(
        Long optionId,
        String option,
        long votes,
        double percentage
) {}
