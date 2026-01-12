package com.szarawara.jakub.votingApp.entity;

import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "elections")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "election", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<VotingOption> options = new ArrayList<>();

    @Column(nullable = false)
    private int minChoices;

    @Column(nullable = false)
    private int maxChoices;

    @Column(nullable = false)
    private Instant startAt;

    @Column(nullable = false)
    private Instant endAt;

    public void applyPatch(UpdateElectionRequest updateElectionRequest) {
        Optional.ofNullable(updateElectionRequest.name())
                .ifPresent(this::setName);

        Optional.ofNullable(updateElectionRequest.minChoices())
                .ifPresent(this::setMinChoices);

        Optional.ofNullable(updateElectionRequest.maxChoices())
                .ifPresent(this::setMaxChoices);

        Optional.ofNullable(updateElectionRequest.startAt())
                .ifPresent(this::setStartAt);

        Optional.ofNullable(updateElectionRequest.endAt())
                .ifPresent(this::setEndAt);

        if (minChoices > maxChoices) {
            throw new InvalidRequestDataException("minChoices cannot be greater than maxChoices");
        }

        Optional.ofNullable(updateElectionRequest.options())
                .ifPresent(this::replaceOptions);
    }

    private void replaceOptions(List<String> newOptions) {
        options.clear();
        newOptions.stream()
                .map(opt -> new VotingOption(null, opt, this))
                .forEach(options::add);
    }
}
