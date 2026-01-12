package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Role;
import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.mapper.UserMapper;
import com.szarawara.jakub.votingApp.repository.UserRepository;
import com.szarawara.jakub.votingApp.request.UserRequest;
import com.szarawara.jakub.votingApp.response.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserRequest userRequest) throws Exception {
        if (isEmailTaken(userRequest.email())) {
            throw new InvalidRequestDataException("Email already taken");
        }

        User user = buildRepoUser(userRequest);
        User createdUser = userRepository.save(user);
        return UserMapper.mapToUserResponse(createdUser);
    }

    private boolean isEmailTaken(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    @Override
    @Transactional
    public UserResponse blockUser(long id) {
        return updateBlockingForUser(id, true);
    }

    private UserResponse updateBlockingForUser(long id, boolean isBlocked) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundAppException("User not found"));
        user.setBlocked(isBlocked);
        User createdUser = userRepository.save(user);
        return UserMapper.mapToUserResponse(createdUser);
    }

    @Override
    @Transactional
    public UserResponse unblockUser(long id) {
        return updateBlockingForUser(id, false);
    }

    private User buildRepoUser(UserRequest userRequest) {
        return new User(null, userRequest.firstName(), userRequest.lastName(), passwordEncoder.encode(userRequest.password()), userRequest.email(), Set.of(Role.ROLE_VOTER), false);
    }
}
