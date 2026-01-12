package com.szarawara.jakub.votingApp.controller;

import com.szarawara.jakub.votingApp.request.CreateElectionRequest;
import com.szarawara.jakub.votingApp.request.UpdateElectionRequest;
import com.szarawara.jakub.votingApp.response.ElectionResponse;
import com.szarawara.jakub.votingApp.service.ElectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/election")
public class ElectionController {

    private final ElectionService electionService;

    public ElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/add")
    public ElectionResponse addNewElection(@Valid @RequestBody CreateElectionRequest createElectionRequest) throws Exception {
        return electionService.addNewElection(createElectionRequest);
    }

    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/update/{id}")
    public ElectionResponse update(@PathVariable long id, @Valid @RequestBody UpdateElectionRequest updateElectionRequest) {
        return electionService.updateElection(id, updateElectionRequest);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/delete/{id}")
    public void update(@PathVariable long id) {
        electionService.deleteElection(id);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/getAll")
    public List<ElectionResponse> getAllElections() {
        return electionService.getAllElections();
    }
}
