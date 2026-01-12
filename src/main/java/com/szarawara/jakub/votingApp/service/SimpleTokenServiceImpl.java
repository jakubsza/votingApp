package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Role;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SimpleTokenServiceImpl implements SimpleTokenService{

    private final Map<String, Role> tokenRoleMap = Map.of(
            "token-for-admin", Role.ROLE_ADMIN,
            "token-for-voter", Role.ROLE_VOTER
    );

    public Role getRole(String token) {
        return tokenRoleMap.get(token);
    }

    public boolean isValid(String token) {
        return tokenRoleMap.containsKey(token);
    }
}
