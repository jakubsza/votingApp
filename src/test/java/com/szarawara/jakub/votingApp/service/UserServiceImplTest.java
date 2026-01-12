package com.szarawara.jakub.votingApp.service;

import com.szarawara.jakub.votingApp.entity.Role;
import com.szarawara.jakub.votingApp.entity.User;
import com.szarawara.jakub.votingApp.exception.EntityNotFoundAppException;
import com.szarawara.jakub.votingApp.exception.InvalidRequestDataException;
import com.szarawara.jakub.votingApp.repository.UserRepository;
import com.szarawara.jakub.votingApp.request.UserRequest;
import com.szarawara.jakub.votingApp.response.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldThrowWhenEmailAlreadyTaken() {
        UserRequest request = new UserRequest(
                "Jan",
                "Kowalski",
                "jan@test.pl",
                "password"
        );

        when(userRepository.findByEmail("jan@test.pl"))
                .thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(InvalidRequestDataException.class)
                .hasMessage("Email already taken");

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldCreateUserSuccessfully() throws Exception {
        UserRequest request = new UserRequest(
                "Jan",
                "Kowalski",
                "jan@test.pl",
                "password"
        );

        User dbResponse = new User(
                1L,
                "Jan",
                "Kowalski",
                "password",
                "jan@test.pl",
                Set.of(Role.ROLE_VOTER),
                false
        );

        when(userRepository.findByEmail("jan@test.pl"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(dbResponse);

        UserResponse response = userService.createUser(request);

        assertThat(response.email()).isEqualTo("jan@test.pl");
        assertThat(response.fullName()).isEqualTo("Jan Kowalski");
        assertThat(response.isBlocked()).isFalse();

        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserNotFoundOnBlock() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.blockUser(1L))
                .isInstanceOf(EntityNotFoundAppException.class)
                .hasMessage("User not found");
    }

    @Test
    void shouldBlockUser() {
        User user = new User();
        user.setId(1L);
        user.setBlocked(false);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.blockUser(1L);

        assertThat(response.isBlocked()).isTrue();
        verify(userRepository).save(user);
    }

    @Test
    void shouldUnblockUser() {
        User user = new User();
        user.setId(1L);
        user.setBlocked(true);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.unblockUser(1L);

        assertThat(response.isBlocked()).isFalse();
        verify(userRepository).save(user);
    }
}
