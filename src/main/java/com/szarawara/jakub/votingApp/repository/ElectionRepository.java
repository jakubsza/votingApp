package com.szarawara.jakub.votingApp.repository;

import com.szarawara.jakub.votingApp.entity.Election;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<Election, Long> {
}
