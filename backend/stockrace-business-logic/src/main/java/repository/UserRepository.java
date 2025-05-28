package repository;

import model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<User> getUsers();
    Optional<User> getUser(long id);
    User createUser(User user);
    void deleteUser(long id);
    User setUser(long id, User user);
}
