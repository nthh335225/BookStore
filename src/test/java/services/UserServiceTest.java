package services;

import models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repositories.ICartRepository;
import repositories.IUserRepository;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class UserServiceTest {
    private static final long USER_ID = 1L;
    private static final String USERNAME = "hanh";
    private static final String PASSWORD = "123456";

    private IUserRepository userRepository;
    private ICartRepository cartRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(IUserRepository.class);
        cartRepository = mock(ICartRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void shouldReturnUser_WhenLoginWithValidCredentials() {
        User user = new User();
        user.setId(USER_ID);
        user.setUsername(USERNAME);
        user.setPassword(PASSWORD);

        when(userRepository.findByUsername(USERNAME)).thenReturn(user);

        User result = userService.login(USERNAME, PASSWORD);

        assertThat(result, notNullValue());
        assertThat(result, allOf(
                hasProperty("username", equalTo(USERNAME)),
                hasProperty("password", equalTo("")),
                hasProperty("id", notNullValue())
        ));
    }

    @Test
    void shouldThrowException_WhenUserNotFound() {
        String username = "unknown";
        when(userRepository.findByUsername(username)).thenReturn(null);

        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> userService.login(username, PASSWORD));

        assertThat(ex.getMessage(), is("User not found"));
    }

    @Test
    void shouldThrowException_WhenPasswordIsInvalid() {
        User user = new User();
        user.setId(USER_ID);
        user.setUsername(USERNAME);
        user.setPassword(PASSWORD);

        when(userRepository.findByUsername(USERNAME)).thenReturn(user);

        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> userService.login(USERNAME, "wrongPassword"));

        assertThat(ex.getMessage(), is("Invalid password"));
    }
}
