package com.szarawara.jakub.votingApp.mapper;

import com.szarawara.jakub.votingApp.entity.Election;
import com.szarawara.jakub.votingApp.entity.VotingOption;
import com.szarawara.jakub.votingApp.response.ElectionResponse;

import java.util.List;

public class ElectionMapper {

    public static ElectionResponse mapToElectionResponse(Election election) {
        List<String> options = election.getOptions().stream()
                .map(VotingOption::getOptionLabel)
                .toList();

        return new ElectionResponse(
                election.getId(),
                election.getName(),
                options,
                election.getMinChoices(),
                election.getMaxChoices(),
                election.getStartAt(),
                election.getEndAt()
        );
    }
}
