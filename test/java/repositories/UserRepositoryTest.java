package repositories;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserRepository Search Methods Tests")
public class UserRepositoryTest {
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        
        userRepository.add(new User("John", "Doe", "john.doe@university.edu"));
        userRepository.add(new User("Jane", "Smith", "jane.smith@university.edu"));
        userRepository.add(new User("John", "Johnson", "john.johnson@university.edu"));
        userRepository.add(new User("Alice", "Doe", "alice.doe@university.edu"));
        userRepository.add(new User("Bob", "Williams", "bob.williams@test.com"));
    }

    @Test
    @DisplayName("Should find users by first name")
    void testFindByFirstName() {
        List<User> results = userRepository.findByFirstName("John");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(u -> "John".equalsIgnoreCase(u.getFirstName())));
    }

    @Test
    @DisplayName("Should find users by first name case insensitive")
    void testFindByFirstNameCaseInsensitive() {
        List<User> results = userRepository.findByFirstName("JOHN");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(u -> "John".equalsIgnoreCase(u.getFirstName())));
    }

    @Test
    @DisplayName("Should return empty list when no users match first name")
    void testFindByFirstNameNoMatch() {
        List<User> results = userRepository.findByFirstName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find users by last name")
    void testFindByLastName() {
        List<User> results = userRepository.findByLastName("Doe");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(u -> "Doe".equalsIgnoreCase(u.getLastName())));
    }

    @Test
    @DisplayName("Should find users by last name case insensitive")
    void testFindByLastNameCaseInsensitive() {
        List<User> results = userRepository.findByLastName("DOE");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no users match last name")
    void testFindByLastNameNoMatch() {
        List<User> results = userRepository.findByLastName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find users by email containing")
    void testFindByEmailContaining() {
        List<User> results = userRepository.findByEmailContaining("university");
        
        assertEquals(4, results.size());
        assertTrue(results.stream().allMatch(u -> 
            u.getEmail() != null && u.getEmail().toLowerCase().contains("university")));
    }

    @Test
    @DisplayName("Should find users by email containing case insensitive")
    void testFindByEmailContainingCaseInsensitive() {
        List<User> results = userRepository.findByEmailContaining("UNIVERSITY");
        
        assertEquals(4, results.size());
    }

    @Test
    @DisplayName("Should find users by partial email")
    void testFindByEmailContainingPartial() {
        List<User> results = userRepository.findByEmailContaining("john");
        
        assertTrue(results.size() >= 2);
        assertTrue(results.stream().anyMatch(u -> u.getEmail().contains("john.doe")));
    }

    @Test
    @DisplayName("Should return empty list when no emails match")
    void testFindByEmailContainingNoMatch() {
        List<User> results = userRepository.findByEmailContaining("nonexistent");
        
        assertTrue(results.isEmpty());
    }
}

