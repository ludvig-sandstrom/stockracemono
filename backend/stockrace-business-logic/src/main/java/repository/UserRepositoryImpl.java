package repository;

import dataaccess.DatabaseHelper;
import dataaccess.exceptions.DataAccessException;
import dataaccess.exceptions.DuplicateKeyException;
import dataaccess.exceptions.UserNotFoundException;
import exceptions.EmailAlreadyExistsException;
import model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserRepositoryImpl implements UserRepository{
    private static final Logger LOG = LoggerFactory.getLogger(UserRepositoryImpl.class);
    private final DatabaseHelper databaseHelper;

    @Inject
    public UserRepositoryImpl(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public User createUser(User user) {
        String sql = "SELECT * FROM create_user(?, ?, ?)";
        try {
            User createdUser = databaseHelper.queryForObject(
                    sql,
                    ps -> {
                        try {
                            ps.setString(1, user.getFirstName());
                            ps.setString(2, user.getLastName());
                            ps.setString(3, user.getEmail());
                        } catch (SQLException sqEx) {
                            LOG.error("Failed to set PreparedStatement parameters for user creation.",sqEx);
                            throw new DataAccessException("Failed to set PreparedStatement parameters for user creation.", sqEx);
                        }
                    },
                    rs -> {
                        return mapRowToUser(rs);
                    }
            );
            if (createdUser == null) {
                throw new RuntimeException("User creation failed: no data returned from the database function");
            }
            return createdUser;
        } catch (DuplicateKeyException duEx) {
            throw new EmailAlreadyExistsException("Email address '" + user.getEmail() + "' already exists", duEx);
        } catch (DataAccessException daEx) {
            throw new RuntimeException("Unexpected error during user creation", daEx);
        }
    }

    @Override
    public void deleteUser(long id) {
        String sql = "SELECT * FROM remove_user(?)";
        try {
            int affectedRows = databaseHelper.update(sql,
                ps -> {
                    try {
                        ps.setLong(1, id);
                    } catch (SQLException sqEx) {
                        LOG.error("Failed to set CallableStatement parameters for soft deleting user with ID: " + id, sqEx);
                        throw new DataAccessException("Failed to set PreparedStatement parameters for user creation.", sqEx);
                    }
                }
            );
            if(affectedRows == 0) {
                LOG.warn("Attempted to soft delete user with ID {} but user was not found.", id);
                throw new UserNotFoundException("User with id: " + id + " not found");
            }
            LOG.info("User with ID {} successfully soft deleted (marked as deleted).", id);
        } catch (DataAccessException daEx) {
            throw new RuntimeException("Unexpected error during user deletion", daEx);
        } catch (UserNotFoundException unfEx) {
            throw unfEx;
        }
    }

    @Override
    public List<User> getUsers() {

        String sql = "SELECT * FROM get_users()";
        try {
            List<User> users = databaseHelper.queryForList(sql,
                    ps -> {
                    },
                    rs -> {
                        return mapRowToUser(rs);
                    }
            );
            LOG.info("successfully retrieved {} users", users.size());
            return users;
        } catch (DataAccessException daEx) {
            LOG.error("data access error occurred during fetch of all users");
            throw new RuntimeException("An unexpected database access error occurred during fetching all users.", daEx);
        }
    }

    @Override
    public Optional<User> getUser(long id) {
        String sql = "SELECT * FROM get_user(?)";
        try{
            User user = databaseHelper.queryForObject(sql,
                    ps -> {
                        try {
                            ps.setLong(1, id);
                        } catch (SQLException sqEx) {
                            LOG.error("Failed to set PreparedStatement parameters for fetching user.",sqEx);
                            throw new DataAccessException("Failed to set PreparedStatement parameters for user creation.", sqEx);
                        }
                    }, rs -> {
                        return mapRowToUser(rs);
                    }
                );
            return Optional.ofNullable(user);
        } catch (DataAccessException daEx) {
            LOG.error("data access error occurred during fetch user with id{}", id, daEx);
            throw new RuntimeException("An unexpected database access error occurred during fetching user with id: " + id, daEx);
        }
     }

    @Override
    public User setUser(long id, User user) {
         String sql = "SELECT * FROM set_user(?, ?, ?, ?)";
         try {
             User updatedUser = databaseHelper.executeAndMapOne(sql,
                     ps -> {
                         try {
                             ps.setLong(1, id);
                             ps.setString(2, user.getFirstName());
                             ps.setString(3, user.getLastName());
                             ps.setString(4, user.getEmail());
                         } catch (SQLException sqEx) {
                             LOG.error("Failed to set PreparedStatement parameters for updating user.", sqEx);
                             throw new DataAccessException("Failed to set PreparedStatement parameters for updating user.", sqEx);
                         }
                     }, rs -> {
                        return mapRowToUser(rs);
                     }
             );
             return updatedUser;
         } catch (DataAccessException daEx) {
             LOG.error("data access error occurred during update of user with id{}", id, daEx);
             throw new RuntimeException("An unexpected database access error occurred during updating user with id: " + id, daEx);
         }
    }

    private User mapRowToUser(ResultSet rs) {
        try {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setFirstName(rs.getString("firstname"));
            user.setLastName(rs.getString("lastname"));
            user.setEmail(rs.getString("email"));
            user.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            user.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
            user.setDeletedAt(rs.getTimestamp("deleted_at") != null ? rs.getTimestamp("deleted_at").toLocalDateTime() : null);
            return user;
        } catch (SQLException sqEx) {
            throw new DataAccessException("Error mapping ResultSet to User óbject", sqEx);
        }
    }

    @FunctionalInterface
    private interface SQLConsumer<T> {
        void accept(T t) throws SQLException;
    }
}
