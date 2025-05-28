package repository;

import dataaccess.DatabaseHelper;
import dataaccess.exceptions.UserNotFoundException;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime; // Använd LocalDateTime
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function; // Behövs för any(Function.class)

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserRepositoryTest {

    @Mock
    private DatabaseHelper databaseHelper;

    @InjectMocks
    private UserRepositoryImpl userRepository; // Testa din implementeringsklass

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateUserSuccess() throws SQLException {
        User newUser = new User();
        newUser.setFirstName("Test");
        newUser.setLastName("User");
        newUser.setEmail("test.user@example.com");

        // 1. Skapa den User som vi FÖRVÄNTAR OSS att createUser ska returnera
        User expectedCreatedUser = new User();
        expectedCreatedUser.setId(1L);
        expectedCreatedUser.setFirstName("Test");
        expectedCreatedUser.setLastName("User");
        expectedCreatedUser.setEmail("test.user@example.com");
        expectedCreatedUser.setCreatedAt(LocalDateTime.now());
        expectedCreatedUser.setUpdatedAt(LocalDateTime.now());
        expectedCreatedUser.setDeletedAt(null);

        // 2. Mocka nu den korrekta metoden: databaseHelper.queryForObject
        when(databaseHelper.queryForObject( // <--- ÄNDRAT FRÅN executeAndMapOne till queryForObject
                anyString(),
                any(Consumer.class),
                any(Function.class)
        )).thenReturn(expectedCreatedUser); // Direkt returnera det förväntade objektet

        // Kör metoden som ska testas
        User created = userRepository.createUser(newUser);

        // Verifiera resultatet
        assertNotNull(created);
        assertEquals(expectedCreatedUser.getId(), created.getId());
        assertEquals(expectedCreatedUser.getFirstName(), created.getFirstName());
        assertEquals(expectedCreatedUser.getLastName(), created.getLastName());
        assertEquals(expectedCreatedUser.getEmail(), created.getEmail());
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getUpdatedAt());
        assertNull(created.getDeletedAt());

        // Verifiera att databaseHelper.queryForObject anropades
        verify(databaseHelper, times(1)).queryForObject(anyString(), any(), any()); // <--- ÄNDRAT VERIFY
    }

    @Test
    void testFindUserByIdFound() throws SQLException {
        long userId = 1L;
        User expectedFoundUser = new User();
        expectedFoundUser.setId(userId);
        expectedFoundUser.setFirstName("Ada");
        expectedFoundUser.setLastName("Lovelace");
        expectedFoundUser.setEmail("ada@example.com");
        expectedFoundUser.setCreatedAt(LocalDateTime.now());
        expectedFoundUser.setUpdatedAt(LocalDateTime.now());
        expectedFoundUser.setDeletedAt(null);

        // Mocka queryForObject för getUser
        when(databaseHelper.queryForObject(
                anyString(),
                any(Consumer.class),
                any(Function.class)
        )).thenReturn(expectedFoundUser);

        // Kör metoden
        Optional<User> foundUserOptional = userRepository.getUser(userId);

        // Verifiera
        assertTrue(foundUserOptional.isPresent());
        User foundUser = foundUserOptional.get();
        assertEquals(userId, foundUser.getId());
        assertEquals("Ada", foundUser.getFirstName());
        assertEquals("Lovelace", foundUser.getLastName());
        assertEquals("ada@example.com", foundUser.getEmail());
        assertNotNull(foundUser.getCreatedAt());
        assertNotNull(foundUser.getUpdatedAt());
        assertNull(foundUser.getDeletedAt());

        // Verifiera att queryForObject anropades
        verify(databaseHelper, times(1)).queryForObject(anyString(), any(), any());
    }

    @Test
    void testFindUserByIdNotFound() throws SQLException {
        long userId = 99L;
        // Mocka queryForObject för att returnera null
        when(databaseHelper.queryForObject(
                anyString(),
                any(Consumer.class),
                any(Function.class)
        )).thenReturn(null);

        // Kör metoden
        Optional<User> notFoundUser = userRepository.getUser(userId);

        // Verifiera
        assertTrue(notFoundUser.isEmpty());
        verify(databaseHelper, times(1)).queryForObject(anyString(), any(), any());
    }

    @Test
    void testGetUsersSuccess() throws SQLException {
        // Skapa en lista med förväntade användare
        User user1 = new User();
        user1.setId(1L); user1.setFirstName("User1"); user1.setLastName("Last1"); user1.setEmail("user1@example.com");
        user1.setCreatedAt(LocalDateTime.now()); user1.setUpdatedAt(LocalDateTime.now()); user1.setDeletedAt(null);

        User user2 = new User();
        user2.setId(2L); user2.setFirstName("User2"); user2.setLastName("Last2"); user2.setEmail("user2@example.com");
        user2.setCreatedAt(LocalDateTime.now()); user2.setUpdatedAt(LocalDateTime.now()); user2.setDeletedAt(null);

        List<User> expectedUsers = List.of(user1, user2); // Använd List.of för en enkel lista

        // Mocka databaseHelper.queryForList
        when(databaseHelper.queryForList(
                anyString(),
                any(Consumer.class), // PreparedStatementConsumer (tom i getUsers())
                any(Function.class)  // ResultSetMapper
        )).thenReturn(expectedUsers);

        // Kör metoden
        List<User> actualUsers = userRepository.getUsers();

        // Verifiera
        assertNotNull(actualUsers);
        assertEquals(2, actualUsers.size());
        assertEquals("User1", actualUsers.get(0).getFirstName());
        assertEquals("User2", actualUsers.get(1).getFirstName());

        // Verifiera att queryForList anropades
        verify(databaseHelper, times(1)).queryForList(anyString(), any(), any());
    }


    @Test
    void testDeleteUserSuccess() throws SQLException {
        long userId = 1L;

        // Mocka databaseHelper.update för att indikera framgång (1 rad påverkad)
        when(databaseHelper.update(
                anyString(),
                any(Consumer.class) // PreparedStatementConsumer
        )).thenReturn(1); // 1 affected row

        // Kör metoden
        userRepository.deleteUser(userId);

        // Verifiera att update anropades
        verify(databaseHelper, times(1)).update(anyString(), any());
        // Inga assertions om returnerat värde då void metod, men man kan verifiera intern status om det finns
    }

    @Test
    void testDeleteUserNotFound() throws SQLException {
        long userId = 99L;

        // Mocka databaseHelper.update för att indikera att ingen rad påverkades
        when(databaseHelper.update(
                anyString(),
                any(Consumer.class)
        )).thenReturn(0); // 0 affected rows

        // Förvänta dig att UserNotFoundException kastas
        assertThrows(UserNotFoundException.class, () -> userRepository.deleteUser(userId));

        // Verifiera att update anropades
        verify(databaseHelper, times(1)).update(anyString(), any());
    }


    @Test
    void testSetUserSuccess() throws SQLException {
        long userId = 1L;
        User userToUpdate = new User();
        userToUpdate.setFirstName("Updated");
        userToUpdate.setLastName("User");
        userToUpdate.setEmail("updated.user@example.com");

        // Skapa det förväntade uppdaterade User-objektet som setUser ska returnera
        User expectedUpdatedUser = new User();
        expectedUpdatedUser.setId(userId);
        expectedUpdatedUser.setFirstName("Updated");
        expectedUpdatedUser.setLastName("User");
        expectedUpdatedUser.setEmail("updated.user@example.com");
        expectedUpdatedUser.setCreatedAt(LocalDateTime.now().minusHours(1)); // Antag en tidigare skapandetid
        expectedUpdatedUser.setUpdatedAt(LocalDateTime.now());
        expectedUpdatedUser.setDeletedAt(null);

        // Mocka databaseHelper.executeAndMapOne för setUser
        when(databaseHelper.executeAndMapOne(
                anyString(),
                any(Consumer.class),
                any(Function.class)
        )).thenReturn(expectedUpdatedUser);

        // Kör metoden
        User actualUpdatedUser = userRepository.setUser(userId, userToUpdate);

        // Verifiera
        assertNotNull(actualUpdatedUser);
        assertEquals(expectedUpdatedUser.getId(), actualUpdatedUser.getId());
        assertEquals(expectedUpdatedUser.getFirstName(), actualUpdatedUser.getFirstName());
        assertEquals(expectedUpdatedUser.getEmail(), actualUpdatedUser.getEmail());

        // Verifiera att executeAndMapOne anropades
        verify(databaseHelper, times(1)).executeAndMapOne(anyString(), any(), any());
    }

    // Lägg till tester för DuplicateKeyException i createUser om du vill

}