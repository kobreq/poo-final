package br.edu.ifpr.forum.service;

import br.edu.ifpr.forum.model.User;
import br.edu.ifpr.forum.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void storesThePasswordAsAHash() {
        when(userRepository.existsByUsernameIgnoreCase("ana")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hash-seguro");
        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.register("ana", "ANA@example.com", "senha123");

        assertEquals("ana", user.getUsername());
        assertEquals("ana@example.com", user.getEmail());
        assertEquals("hash-seguro", user.getPasswordHash());
    }

    @Test
    void refusesANameThatIsAlreadyTaken() {
        when(userRepository.existsByUsernameIgnoreCase("ana")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.register("ana", "ana@example.com", "senha123"));

        verify(passwordEncoder, never()).encode("senha123");
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any(User.class));
    }
}
