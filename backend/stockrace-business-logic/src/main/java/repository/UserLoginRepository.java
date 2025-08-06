package repository;

import model.UserLogin;

import java.util.Optional;

public interface UserLoginRepository {
    Optional<UserLogin> getUserLogin(long userId, long methodId);
    UserLogin createUserLogin(long userId, long methodId, String salt, String passwordHash);
    UserLogin setUserLogin(long userId, long methodId, String salt, String passwordHash);
}
