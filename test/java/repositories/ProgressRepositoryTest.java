package repositories;

import model.Client;
import model.Coach;
import model.Level;
import model.Progress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProgressRepository Search Methods Tests")
public class ProgressRepositoryTest {
    private ProgressRepository progressRepository;
    private Client client1;
    private Client client2;

    @BeforeEach
    void setUp() {
        progressRepository = new ProgressRepository();
        
        Coach coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
        client1 = new Client("Laura", "Lopez", "laura.lopez@university.edu", Level.BEGINNER, coach1);
        client2 = new Client("Kevin", "Kim", "kevin.kim@university.edu", Level.ADVANCED, coach1);
        
        long now = System.currentTimeMillis();
        progressRepository.add(new Progress(new Date(now - 86_400_000L), 72.5, 23.1, client1));
        progressRepository.add(new Progress(new Date(now), 70.0, 22.4, client1));
        progressRepository.add(new Progress(new Date(now - 43_200_000L), 75.0, 24.0, client2));
        progressRepository.add(new Progress(new Date(now + 43_200_000L), 68.5, 21.8, client2));
    }

    @Test
    @DisplayName("Should find progress entries by client")
    void testFindByClient() {
        List<Progress> results = progressRepository.findByClient(client1);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getClient() != null && p.getClient().equals(client1)));
    }

    @Test
    @DisplayName("Should find progress entries by different client")
    void testFindByClientDifferent() {
        List<Progress> results = progressRepository.findByClient(client2);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getClient() != null && p.getClient().equals(client2)));
    }

    @Test
    @DisplayName("Should return empty list when no progress entries match client")
    void testFindByClientNoMatch() {
        Client nonExistentClient = new Client("Non", "Existent", "non@test.com", Level.BEGINNER, 
                new Coach("Coach", "Test", "coach@test.com", 1));
        List<Progress> results = progressRepository.findByClient(nonExistentClient);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find progress entries by date range")
    void testFindByDateRange() {
        long now = System.currentTimeMillis();
        Date from = new Date(now - 50_000_000L);
        Date to = new Date(now + 50_000_000L);
        
        List<Progress> results = progressRepository.findByDateRange(from, to);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> {
            Date date = p.getDate();
            if (date == null) return false;
            return !date.before(from) && !date.after(to);
        }));
    }

    @Test
    @DisplayName("Should find progress entries with null from date")
    void testFindByDateRangeNullFrom() {
        long now = System.currentTimeMillis();
        Date to = new Date(now + 100_000_000L);
        
        List<Progress> results = progressRepository.findByDateRange(null, to);
        
        assertTrue(results.size() >= 2);
        assertTrue(results.stream().allMatch(p -> {
            Date date = p.getDate();
            return date != null && !date.after(to);
        }));
    }

    @Test
    @DisplayName("Should return empty list when no progress entries match date range")
    void testFindByDateRangeNoMatch() {
        Date from = new Date(System.currentTimeMillis() + 1_000_000_000L);
        Date to = new Date(System.currentTimeMillis() + 2_000_000_000L);
        
        List<Progress> results = progressRepository.findByDateRange(from, to);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find progress entries by weight range")
    void testFindByWeightRange() {
        List<Progress> results = progressRepository.findByWeightRange(70.0, 73.0);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> {
            double weight = p.getWeight();
            return weight >= 70.0 && weight <= 73.0;
        }));
    }

    @Test
    @DisplayName("Should find progress entries with exact weight")
    void testFindByWeightRangeExact() {
        List<Progress> results = progressRepository.findByWeightRange(72.5, 72.5);
        
        assertEquals(1, results.size());
        assertEquals(72.5, results.get(0).getWeight(), 0.01);
    }

    @Test
    @DisplayName("Should return empty list when no progress entries match weight range")
    void testFindByWeightRangeNoMatch() {
        List<Progress> results = progressRepository.findByWeightRange(100.0, 200.0);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find progress entries by BMI range")
    void testFindByBmiRange() {
        List<Progress> results = progressRepository.findByBmiRange(22.0, 24.0);
        
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(p -> {
            double bmi = p.getBmi();
            return bmi >= 22.0 && bmi <= 24.0;
        }));
    }

    @Test
    @DisplayName("Should find progress entries with exact BMI")
    void testFindByBmiRangeExact() {
        List<Progress> results = progressRepository.findByBmiRange(23.1, 23.1);
        
        assertEquals(1, results.size());
        assertEquals(23.1, results.get(0).getBmi(), 0.01);
    }

    @Test
    @DisplayName("Should return empty list when no progress entries match BMI range")
    void testFindByBmiRangeNoMatch() {
        List<Progress> results = progressRepository.findByBmiRange(30.0, 40.0);
        
        assertTrue(results.isEmpty());
    }
}

