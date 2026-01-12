package com.szarawara.jakub.votingApp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vote_options")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VoteOption {

    @EmbeddedId
    private VoteOptionId id = new VoteOptionId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("voteId")
    @JoinColumn(name = "vote_id")
    private Vote vote;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("votingOptionId")
    @JoinColumn(name = "voting_option_id")
    private VotingOption votingOption;
}
