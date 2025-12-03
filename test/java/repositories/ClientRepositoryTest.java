package repositories;

import model.Client;
import model.Coach;
import model.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClientRepository Search Methods Tests")
public class ClientRepositoryTest {
    private ClientRepository clientRepository;
    private Coach coach1;
    private Coach coach2;

    @BeforeEach
    void setUp() {
        clientRepository = new ClientRepository();
        
        coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
        coach2 = new Coach("Charlie", "Brown", "charlie.brown@university.edu", 10);
        
        clientRepository.add(new Client("Laura", "Lopez", "laura.lopez@university.edu", Level.BEGINNER, coach1));
        clientRepository.add(new Client("Kevin", "Kim", "kevin.kim@university.edu", Level.ADVANCED, coach2));
        clientRepository.add(new Client("Sarah", "Johnson", "sarah.johnson@university.edu", Level.INTERMEDIATE, coach1));
        clientRepository.add(new Client("Mike", "Lopez", "mike.lopez@university.edu", Level.BEGINNER, coach2));
    }

    @Test
    @DisplayName("Should find clients by first name")
    void testFindByFirstName() {
        List<Client> results = clientRepository.findByFirstName("Laura");
        
        assertEquals(1, results.size());
        assertEquals("Laura", results.get(0).getFirstName());
    }

    @Test
    @DisplayName("Should find clients by first name case insensitive")
    void testFindByFirstNameCaseInsensitive() {
        List<Client> results = clientRepository.findByFirstName("LAURA");
        
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no clients match first name")
    void testFindByFirstNameNoMatch() {
        List<Client> results = clientRepository.findByFirstName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find clients by last name")
    void testFindByLastName() {
        List<Client> results = clientRepository.findByLastName("Lopez");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> "Lopez".equalsIgnoreCase(c.getLastName())));
    }

    @Test
    @DisplayName("Should find clients by last name case insensitive")
    void testFindByLastNameCaseInsensitive() {
        List<Client> results = clientRepository.findByLastName("LOPEZ");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no clients match last name")
    void testFindByLastNameNoMatch() {
        List<Client> results = clientRepository.findByLastName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find clients by level")
    void testFindByLevel() {
        List<Client> results = clientRepository.findByLevel(Level.BEGINNER);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> c.getLevel() == Level.BEGINNER));
    }

    @Test
    @DisplayName("Should find clients by intermediate level")
    void testFindByLevelIntermediate() {
        List<Client> results = clientRepository.findByLevel(Level.INTERMEDIATE);
        
        assertEquals(1, results.size());
        assertEquals(Level.INTERMEDIATE, results.get(0).getLevel());
    }

    @Test
    @DisplayName("Should return empty list when no clients match level")
    void testFindByLevelNoMatch() {
        List<Client> advancedResults = clientRepository.findByLevel(Level.ADVANCED);
        assertEquals(1, advancedResults.size());
    }

    @Test
    @DisplayName("Should find clients by coach")
    void testFindByCoach() {
        List<Client> results = clientRepository.findByCoach(coach1);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> c.getCoach() != null && c.getCoach().equals(coach1)));
    }

    @Test
    @DisplayName("Should find clients by different coach")
    void testFindByCoachDifferent() {
        List<Client> results = clientRepository.findByCoach(coach2);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> c.getCoach() != null && c.getCoach().equals(coach2)));
    }

    @Test
    @DisplayName("Should return empty list when no clients match coach")
    void testFindByCoachNoMatch() {
        Coach nonExistentCoach = new Coach("Non", "Existent", "non@test.com", 1);
        List<Client> results = clientRepository.findByCoach(nonExistentCoach);
        
        assertTrue(results.isEmpty());
    }
}

