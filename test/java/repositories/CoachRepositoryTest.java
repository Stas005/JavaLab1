package repositories;

import model.Coach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CoachRepository Search Methods Tests")
public class CoachRepositoryTest {
    private CoachRepository coachRepository;

    @BeforeEach
    void setUp() {
        coachRepository = new CoachRepository();
        
        coachRepository.add(new Coach("Alice", "Williams", "alice.williams@university.edu", 5));
        coachRepository.add(new Coach("Charlie", "Brown", "charlie.brown@university.edu", 10));
        coachRepository.add(new Coach("David", "Wilson", "david.wilson@university.edu", 7));
        coachRepository.add(new Coach("Alice", "Smith", "alice.smith@university.edu", 3));
        coachRepository.add(new Coach("Emma", "Brown", "emma.brown@university.edu", 15));
    }

    @Test
    @DisplayName("Should find coaches by first name")
    void testFindByFirstName() {
        List<Coach> results = coachRepository.findByFirstName("Alice");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> "Alice".equalsIgnoreCase(c.getFirstName())));
    }

    @Test
    @DisplayName("Should find coaches by first name case insensitive")
    void testFindByFirstNameCaseInsensitive() {
        List<Coach> results = coachRepository.findByFirstName("ALICE");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no coaches match first name")
    void testFindByFirstNameNoMatch() {
        List<Coach> results = coachRepository.findByFirstName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find coaches by last name")
    void testFindByLastName() {
        List<Coach> results = coachRepository.findByLastName("Brown");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> "Brown".equalsIgnoreCase(c.getLastName())));
    }

    @Test
    @DisplayName("Should find coaches by last name case insensitive")
    void testFindByLastNameCaseInsensitive() {
        List<Coach> results = coachRepository.findByLastName("BROWN");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no coaches match last name")
    void testFindByLastNameNoMatch() {
        List<Coach> results = coachRepository.findByLastName("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find coaches by experience range")
    void testFindByExperienceRange() {
        List<Coach> results = coachRepository.findByExperienceRange(5, 10);
        
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(c -> {
            int exp = c.getExperienceYears();
            return exp >= 5 && exp <= 10;
        }));
    }

    @Test
    @DisplayName("Should find coaches with minimum experience")
    void testFindByExperienceRangeMinimum() {
        List<Coach> results = coachRepository.findByExperienceRange(10, 20);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(c -> c.getExperienceYears() >= 10));
    }

    @Test
    @DisplayName("Should return empty list when no coaches match experience range")
    void testFindByExperienceRangeNoMatch() {
        List<Coach> results = coachRepository.findByExperienceRange(20, 30);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find coaches with exact experience")
    void testFindByExperienceRangeExact() {
        List<Coach> results = coachRepository.findByExperienceRange(7, 7);
        
        assertEquals(1, results.size());
        assertEquals(7, results.get(0).getExperienceYears());
    }
}

