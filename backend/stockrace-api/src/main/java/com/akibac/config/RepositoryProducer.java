package com.akibac.config;

import dataaccess.DatabaseHelper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import repository.UserRepository;
import repository.UserRepositoryImpl;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

@ApplicationScoped
public class RepositoryProducer {

    @Inject
    DataSource dataSource;

    @Produces
    @ApplicationScoped
    public DatabaseHelper produceDatabaseHelper() {
        Supplier<Connection> connectionSupplier = () -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException sqEx) {
                throw new RuntimeException("Failed to get new Database Connection from datasource", sqEx);
            }
        };
        return new DatabaseHelper(connectionSupplier);
    }


    @Produces
    @ApplicationScoped
    public UserRepository createUserRepository(DatabaseHelper databaseHelper) {
        return new UserRepositoryImpl(databaseHelper);
    }
}
