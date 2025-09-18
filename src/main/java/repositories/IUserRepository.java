package repositories;

import models.User;

import java.util.Optional;

public interface IUserRepository {
    User findByUsername(String username);
    User findById(long id);
}

