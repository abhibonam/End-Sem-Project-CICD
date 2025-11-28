package com.naresh.loginapp.dto;

import java.util.Map;

public class ElectionVoteCountDTO {
    private Long electionId;
    private String description;
    private String issueDate;
    private String endDate;
    private Map<String, Integer> candidateVotes;

    public Long getElectionId() { return electionId; }
    public void setElectionId(Long electionId) { this.electionId = electionId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public Map<String, Integer> getCandidateVotes() { return candidateVotes; }
    public void setCandidateVotes(Map<String, Integer> candidateVotes) { this.candidateVotes = candidateVotes; }
}