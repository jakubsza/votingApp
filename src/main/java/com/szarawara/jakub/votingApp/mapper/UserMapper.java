package com.szarawara.jakub.votingApp.mapper;

import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.response.UserResponse;

public class UserMapper {

    public static UserResponse mapToUserResponse(User user) {
        return new UserResponse(user.getId(),user.getFirstName() + " " + user.getLastName(), user.getEmail(), user.getRoles(), user.isBlocked());
    }
}
