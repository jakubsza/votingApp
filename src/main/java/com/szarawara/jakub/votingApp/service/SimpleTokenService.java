package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Role;

public interface SimpleTokenService {

    Role getRole(String token);
    boolean isValid(String token);
}
