package com.szarawara.jakub.votingApp.repository;

import com.szarawara.jakub.votingApp.entity.VotingOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VotingOptionRepository extends JpaRepository<VotingOption, Long> {
    List<VotingOption> findAllByIdIn(List<Long> ids);
}
