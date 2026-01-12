package com.szarawara.jakub.votingApp.request;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public record CreateElectionRequest(

        @NotEmpty(message = "Election name must not be empty")
        @Size(min = 3, max = 300, message = "Election name must be at least 3 characters long")
        String name,

        @NotEmpty(message = "Election must contain at least one voting option")
        List<@NotBlank String> options,

        @Min(value = 1, message = "Minimum number of choices must be at least 1")
        int minChoices,

        @Min(value = 1, message = "Maximum number of choices must be at least 1")
        int maxChoices,

        @NotNull(message = "Start date must not be null")
        Instant startAt,

        @NotNull(message = "End date must not be null")
        Instant endAt
) {}
