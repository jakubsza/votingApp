package com.szarawara.jakub.votingApp.response;

import java.time.Instant;
import java.util.List;

public record ElectionResponse(
        long id,
        String name,
        List<String> options,
        int minChoices,
        int maxChoices,
        Instant startAt,
        Instant endAt
) {}
