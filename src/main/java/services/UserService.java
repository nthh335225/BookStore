package services;

import models.Cart;
import models.User;
import repositories.ICartRepository;
import repositories.IUserRepository;

import java.util.HashMap;
import java.util.Map;

public class UserService {
    private IUserRepository userRepository;

    public UserService(IUserRepository  userRepository)
    {
        this.userRepository = userRepository;
    }

    public User login(String username, String password)
    {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (!user.password.equals(password)) {
            throw new IllegalArgumentException("Invalid password");
        }

        // Ẩn password
        user.setPassword("");

        return user;
    }
}
