package com.szarawara.jakub.votingApp.controller;

import com.szarawara.jakub.votingApp.request.VoteRequest;
import com.szarawara.jakub.votingApp.response.ElectionResultResponse;
import com.szarawara.jakub.votingApp.response.VoteResponse;
import com.szarawara.jakub.votingApp.service.VotingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/voting")
public class VotingController {

    private final VotingService votingService;

    public VotingController(VotingService votingService) {
        this.votingService = votingService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/vote")
    public VoteResponse vote(@RequestBody VoteRequest voteRequest) {
        return votingService.vote(voteRequest);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/results/{id}")
    public ElectionResultResponse getVotingResults(@PathVariable Long id) {
        return votingService.calculateResults(id);
    }
}
