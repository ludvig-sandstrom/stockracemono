package repository;

import dataaccess.DatabaseHelper;
import dataaccess.exceptions.DataAccessException;
import dataaccess.exceptions.DuplicateKeyException;
import exceptions.UserLoginAlreadyExistsException;
import jakarta.inject.Inject;
import model.UserLogin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserLoginRepositoryImpl implements UserLoginRepository{
    private static final Logger LOG = LoggerFactory.getLogger(UserLoginRepositoryImpl.class);
    private final DatabaseHelper databaseHelper;

    @Inject
    public UserLoginRepositoryImpl(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public Optional<UserLogin> getUserLogin(long userId, long methodId) {
        return Optional.empty();
    }

    @Override
    public UserLogin createUserLogin(long userId, long methodId, String salt, String passwordHash) {
        String sql = "SELECT * FROM create_user_login(?, ?, ?, ?)";
        try{
            UserLogin userLogin = databaseHelper.queryForObject(
                    sql,
                    ps -> {
                        try {
                            ps.setLong(1, userId);
                            ps.setLong(2, methodId);
                            ps.setString(3, salt);
                            ps.setString(4, passwordHash);
                        } catch (SQLException sqEx) {
                            LOG.error("failed to set parameters for SQL", sqEx);
                            throw new DataAccessException("Failed to set PreparedStatement parameters for UserLogin creation.", sqEx);
                        }
                    },
                    rs -> {
                        return mapRowToUserLogin(rs);
                    }
            );
        } catch(DuplicateKeyException duEx) {
            throw new UserLoginAlreadyExistsException( String.format("UserLogin for user with id %s and method id %s already exists", String.valueOf(userId), String.valueOf(methodId)),duEx);
        } catch (DataAccessException daEx) {
            throw new RuntimeException("unexptected error whan creating UserLogin", daEx);
        }
        return null;
    }

    @Override
    public UserLogin setUserLogin(long userId, long methodId, String salt, String passwordHash) {
        return null;
    }
    private static LocalDateTime fromTimeStamp(ResultSet rs, String fieldName) throws SQLException {
        return rs.getTimestamp(fieldName) != null ? rs.getTimestamp(fieldName).toLocalDateTime() : null;
    }
    private UserLogin mapRowToUserLogin(ResultSet rs) {
        UserLogin userLogin = new UserLogin();
        try {
            userLogin.setId(rs.getLong("id"));
            userLogin.setFirstName(rs.getString("firstname"));
            userLogin.setLastName(rs.getString("lastname"));
            userLogin.setEmail(rs.getString("email"));
            userLogin.setCreatedAt(fromTimeStamp(rs, "created_at"));
            userLogin.setUpdatedAt(fromTimeStamp(rs, "updated_at"));
            userLogin.setDeletedAt(fromTimeStamp(rs, "deleted_at"));
            userLogin.setMethodId(rs.getLong("method_id"));
            userLogin.setMethodName(rs.getString("method_name"));
            userLogin.setSalt(rs.getString("salt"));
            userLogin.setPasswordHash(rs.getString("password_hash"));
            return userLogin;
        } catch (SQLException sqEx) {
            throw new DataAccessException("error when mapping resultset to UserLogin", sqEx);
        }
    }
}
