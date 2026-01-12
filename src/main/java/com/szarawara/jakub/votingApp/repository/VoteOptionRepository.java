package com.szarawara.jakub.votingApp.repository;

import com.szarawara.jakub.votingApp.entity.VoteOption;
import com.szarawara.jakub.votingApp.entity.VoteOptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VoteOptionRepository extends JpaRepository<VoteOption, VoteOptionId> {

    @Query("""
        select vo.votingOption.id, count(vo)
        from VoteOption vo
        where vo.vote.election.id = :electionId
        group by vo.votingOption.id
    """)
    List<Object[]> countVotesPerOption(Long electionId);

    @Query("""
        select count(vo)
        from VoteOption vo
        where vo.vote.election.id = :electionId
    """)
    long countAllVotes(Long electionId);
}
