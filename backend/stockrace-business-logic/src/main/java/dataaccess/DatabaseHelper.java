package dataaccess;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import dataaccess.exceptions.DataAccessException;
import dataaccess.exceptions.DuplicateKeyException;
import org.slf4j.Logger;         // Import SLF4J Logger
import org.slf4j.LoggerFactory;  // Import SLF4J LoggerFactory

public class DatabaseHelper {
    private final Supplier<Connection> connectionSupplier;
    private static final Logger LOG = LoggerFactory.getLogger(DatabaseHelper.class);
    public DatabaseHelper(Supplier<Connection> connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }

    /**
     * Executes a SELECT query that is expected to return a single object.
     * Handles SQLException and translates to DataAccessException.
     *
     * @param sql The SQL query string.
     * @param psSetter A Consumer to set parameters on the PreparedStatement.
     * @param rowMapper A Function to map a ResultSet row to the desired object type T.
     * @return The mapped object, or null if no row is found.
     * @throws DataAccessException if a database error occurs.
     */

    public <T> T queryForObject(String sql, Consumer<PreparedStatement> psSetter, Function<ResultSet, T> rowMapper) {
        try(Connection conn = connectionSupplier.get();
        PreparedStatement ps = conn.prepareStatement(sql)) {
            psSetter.accept(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rowMapper.apply(rs);
                }
                return null;
            }
        } catch (SQLException sqEx) {
            return handleSQLException(sqEx, "Error executing query: " + sql);
        }
    }

    /**
     * Executes a SELECT query that is expected to return a list of objects.
     *
     * @param sql The SQL query string.
     * @param psSetter A Consumer to set parameters on the PreparedStatement.
     * @param rowMapper A Function to map a ResultSet row to the desired object type T.
     * @return A list of mapped objects.
     * @throws DataAccessException if a database error occurs.
     */

    public <T> List<T> queryForList(String sql, Consumer<PreparedStatement> psSetter, Function<ResultSet, T> rowMapper) {
        List<T> results = new ArrayList<>();
        try(Connection conn = connectionSupplier.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                psSetter.accept(ps);
            try(ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    results.add(rowMapper.apply(rs));
                }
            }
        } catch (SQLException sqEx) {
            return handleSQLException(sqEx, "Error executing query for list " + sql);
        }
        return results;
    }

    /**
     * Executes an INSERT, UPDATE, or DELETE query.
     *
     * @param sql The SQL query string.
     * @param psSetter A Consumer to set parameters on the PreparedStatement.
     * @return The number of rows affected.
     * @throws DataAccessException if a database error occurs.
     */

    public int update(String sql, Consumer<PreparedStatement> psSetter) {
        try (Connection conn = connectionSupplier.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            psSetter.accept(ps);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException sqEx) {
            return handleSQLException(sqEx, "Error executing update: " + sql);
        }
        return 0;
    }

    /**
     * Executes a PreparedStatement (typically a SELECT, often calling a database function/procedure with side effects)
     * and maps the first resulting row to an object of type T.
     *
     * @param sql The SQL query string (e.g., "SELECT * FROM my_function(?,?)").
     * @param psSetter A Consumer to set parameters on the PreparedStatement.
     * @param rowMapper A Function to map a ResultSet row to an object of type T.
     * @return An object of type T if a row is found, otherwise null.
     * @throws DataAccessException if a SQLException occurs during execution or mapping.
     */

    public <T> T executeAndMapOne(String sql, Consumer<PreparedStatement> psSetter, Function<ResultSet, T> rowMapper) {
        try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                psSetter.accept(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rowMapper.apply(rs);
                }
                return null;
            }
        } catch (SQLException sqEx) {
            return handleSQLException(sqEx, "Error executing and mapping one result for SQL: " + sql);
        }
    }

    /**
     * Executes a SQL callable statement (e.g., "{call my_procedure(?,?)}").
     * Designed for calling stored procedures/functions that perform DML and return an update count.
     *
     * @param callableSql The SQL string for the callable statement (e.g., "{call remove_user(?)}").
     * @param csSetter A Consumer to set parameters on the CallableStatement.
     * @return The update count (number of rows affected).
     * @throws DataAccessException if a SQLException occurs.
     */

    public int executeCallable(String callableSql, Consumer<CallableStatement> csSetter) {
        try (Connection conn = connectionSupplier.get();
             CallableStatement cs = conn.prepareCall(callableSql)) { // VIKTIGT: Använd prepareCall()
             csSetter.accept(cs);
             return cs.executeUpdate(); // CallableStatement har också executeUpdate()
        } catch (SQLException e) {
            return handleSQLException(e, "Error executing callable statement: " + callableSql);
        }
    }

    private <T> T handleSQLException(SQLException sqEx, String message) {
        LOG.error("SQL Exception: " + message, sqEx);
        if("23505".equals(sqEx.getSQLState())) {
            throw new DuplicateKeyException(message + " - Duplicate key violation.", sqEx);
        }
        throw new DataAccessException(message + " - An unexpected database error accurred", sqEx);
    }
}
