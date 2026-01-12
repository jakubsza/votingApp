package com.szarawara.jakub.votingApp.controller;


import com.szarawara.jakub.votingApp.request.UserRequest;
import com.szarawara.jakub.votingApp.response.UserResponse;
import com.szarawara.jakub.votingApp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/create")
    public UserResponse createUser(@Valid @RequestBody UserRequest userRequest) throws Exception {
        return userService.createUser(userRequest);
    }
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/block/{id}")
    public UserResponse blockUser(@PathVariable long id) {
        return userService.blockUser(id);
    }


    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/unblock/{id}")
    public UserResponse unblockUser(@PathVariable long id) {
        return userService.unblockUser(id);
    }
}
