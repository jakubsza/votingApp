package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.request.UserRequest;
import com.szarawara.jakub.votingApp.response.UserResponse;

public interface UserService {

    UserResponse createUser(UserRequest userRequest) throws Exception;

    UserResponse blockUser(long id);
    UserResponse unblockUser(long id);

}
