package com.szarawara.jakub.votingApp.repository;

import com.szarawara.jakub.votingApp.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    boolean existsByUserIdAndElectionId(Long userId, Long electionId);
}
