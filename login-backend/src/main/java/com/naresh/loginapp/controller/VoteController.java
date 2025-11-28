package com.naresh.loginapp.controller;

import com.naresh.loginapp.entity.Vote;
import com.naresh.loginapp.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/votes")
@CrossOrigin(origins = {
        "http://localhost:3000",   // old
        "http://localhost:30000"   // Kubernetes frontend
})
public class VoteController {

    @Autowired
    private VoteRepository voteRepository;

    @PostMapping
    public ResponseEntity<String> castVote(@RequestBody Vote vote) {
        // Check if user already voted in this election
        if(voteRepository.findByUserEmailAndElectionId(vote.getUserEmail(), vote.getElectionId()).isPresent()) {
            return ResponseEntity.badRequest().body("You have already voted in this election");
        }

        voteRepository.save(vote);
        return ResponseEntity.ok("Vote cast successfully for " + vote.getCandidate());
    }
}