package com.naresh.loginapp.controller;

import com.naresh.loginapp.dto.ElectionVoteCountDTO;
import com.naresh.loginapp.entity.Election;
import com.naresh.loginapp.repository.ElectionRepository;
import com.naresh.loginapp.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@CrossOrigin(origins = "http://localhost:5174")
@RestController
@RequestMapping("/api/elections")
public class ElectionController {

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private VoteRepository voteRepository;

    // Create a new election
    @PostMapping("/create")
    public Election createElection(@RequestBody Election election) {
        return electionRepository.save(election);
    }

    // Fetch all elections
    @GetMapping
    public List<Election> getAllElections() {
        return electionRepository.findAll();
    }

    // Fetch active elections for users
    @GetMapping("/active")
    public List<Election> getActiveElections() {
        LocalDate today = LocalDate.now();
        return electionRepository.findAll().stream()
                .filter(e -> !today.isBefore(LocalDate.parse(e.getIssueDate())) &&
                             !today.isAfter(LocalDate.parse(e.getEndDate())))
                .toList();
    }

    // Fetch all elections with vote counts (for admin)
    @GetMapping("/with-votes")
    public List<ElectionVoteCountDTO> getElectionsWithVotes() {
        List<ElectionVoteCountDTO> result = new ArrayList<>();
        List<Election> elections = electionRepository.findAll();

        for (Election e : elections) {
            ElectionVoteCountDTO dto = new ElectionVoteCountDTO();
            dto.setElectionId(e.getId());
            dto.setDescription(e.getDescription());
            dto.setIssueDate(e.getIssueDate());
            dto.setEndDate(e.getEndDate());

            Map<String, Integer> votesMap = new HashMap<>();
            for (String candidate : e.getCandidates()) {
                int voteCount = voteRepository.countByElectionIdAndCandidate(e.getId(), candidate);
                votesMap.put(candidate, voteCount);
            }

            dto.setCandidateVotes(votesMap);
            result.add(dto);
        }

        return result;
    }
    @DeleteMapping("/{id}")
    public String deleteElection(@PathVariable Long id) {
        // Optional: you can also delete votes related to this election
        voteRepository.deleteAll(voteRepository.findAll().stream()
                .filter(v -> v.getElectionId().equals(id))
                .toList());

        electionRepository.deleteById(id);
        return "Election deleted successfully!";
    }
}