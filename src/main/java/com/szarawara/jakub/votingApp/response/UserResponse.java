package com.szarawara.jakub.votingApp.response;

import com.szarawara.jakub.votingApp.entity.Role;
import java.util.Set;

public record UserResponse(
        long id,
        String fullName,
        String email,
        Set<Role> roles,
        boolean isBlocked
) {}
