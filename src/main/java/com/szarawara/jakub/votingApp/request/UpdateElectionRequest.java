package com.szarawara.jakub.votingApp.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record UpdateElectionRequest(

        @Size(min = 3, max = 300)
        String name,

        List<@NotBlank String> options,

        @Min(1)
        Integer minChoices,

        @Min(1)
        Integer maxChoices,

        Instant startAt,
        Instant endAt
) {}
