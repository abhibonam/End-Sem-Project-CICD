package com.naresh.loginapp.repository;

import com.naresh.loginapp.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByUserEmailAndElectionId(String userEmail, Long electionId);
    int countByElectionIdAndCandidate(Long electionId, String candidate);
}