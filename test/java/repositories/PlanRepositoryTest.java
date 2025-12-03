package repositories;

import model.Client;
import model.Coach;
import model.Level;
import model.Plan;
import model.Workout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PlanRepository Search Methods Tests")
public class PlanRepositoryTest {
    private PlanRepository planRepository;
    private Client client1;
    private Client client2;
    private Workout workout1;
    private Workout workout2;
    private Workout workout3;

    @BeforeEach
    void setUp() {
        planRepository = new PlanRepository();
        
        Coach coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
        client1 = new Client("Laura", "Lopez", "laura.lopez@university.edu", Level.BEGINNER, coach1);
        client2 = new Client("Kevin", "Kim", "kevin.kim@university.edu", Level.ADVANCED, coach1);
        
        workout1 = Workout.createWorkout("Cardio Blast", 30, model.Intensity.HIGH, 
                Arrays.asList(model.Exercise.createExercise("Push-ups", 10, 3)));
        workout2 = Workout.createWorkout("Strength Builder", 45, model.Intensity.MEDIUM, 
                Arrays.asList(model.Exercise.createExercise("Sit-ups", 15, 3)));
        workout3 = Workout.createWorkout("Full Body", 60, model.Intensity.HIGH, 
                Arrays.asList(model.Exercise.createExercise("Squats", 12, 4)));
        
        long now = System.currentTimeMillis();
        planRepository.add(new Plan(new ArrayList<>(Arrays.asList(workout1)), 
                new Date(now + 86_400_000L), client1));
        planRepository.add(new Plan(new ArrayList<>(Arrays.asList(workout2)), 
                new Date(now + 172_800_000L), client2));
        planRepository.add(new Plan(new ArrayList<>(Arrays.asList(workout1, workout2)), 
                new Date(now + 259_200_000L), client1));
        planRepository.add(new Plan(new ArrayList<>(Arrays.asList(workout1, workout2, workout3)), 
                new Date(now + 345_600_000L), client2));
    }

    @Test
    @DisplayName("Should find plans by client")
    void testFindByClient() {
        List<Plan> results = planRepository.findByClient(client1);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getClient() != null && p.getClient().equals(client1)));
    }

    @Test
    @DisplayName("Should find plans by different client")
    void testFindByClientDifferent() {
        List<Plan> results = planRepository.findByClient(client2);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getClient() != null && p.getClient().equals(client2)));
    }

    @Test
    @DisplayName("Should return empty list when no plans match client")
    void testFindByClientNoMatch() {
        Client nonExistentClient = new Client("Non", "Existent", "non@test.com", Level.BEGINNER, 
                new Coach("Coach", "Test", "coach@test.com", 1));
        List<Plan> results = planRepository.findByClient(nonExistentClient);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find plans by start date range")
    void testFindByStartDateRange() {
        long now = System.currentTimeMillis();
        Date from = new Date(now + 80_000_000L);
        Date to = new Date(now + 180_000_000L);
        
        List<Plan> results = planRepository.findByStartDateRange(from, to);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> {
            Date startDate = p.getStartDate();
            if (startDate == null) return false;
            return !startDate.before(from) && !startDate.after(to);
        }));
    }

    @Test
    @DisplayName("Should find plans with null from date")
    void testFindByStartDateRangeNullFrom() {
        long now = System.currentTimeMillis();
        Date to = new Date(now + 200_000_000L);
        
        List<Plan> results = planRepository.findByStartDateRange(null, to);
        
        assertTrue(results.size() >= 2);
        assertTrue(results.stream().allMatch(p -> {
            Date startDate = p.getStartDate();
            return startDate != null && !startDate.after(to);
        }));
    }

    @Test
    @DisplayName("Should return empty list when no plans match date range")
    void testFindByStartDateRangeNoMatch() {
        Date from = new Date(System.currentTimeMillis() + 1_000_000_000L);
        Date to = new Date(System.currentTimeMillis() + 2_000_000_000L);
        
        List<Plan> results = planRepository.findByStartDateRange(from, to);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find plans by workout count range")
    void testFindByWorkoutCountRange() {
        List<Plan> results = planRepository.findByWorkoutCountRange(1, 2);
        
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(p -> {
            int count = p.getWorkouts() == null ? 0 : p.getWorkouts().size();
            return count >= 1 && count <= 2;
        }));
    }

    @Test
    @DisplayName("Should find plans with exact workout count")
    void testFindByWorkoutCountRangeExact() {
        List<Plan> results = planRepository.findByWorkoutCountRange(3, 3);
        
        assertEquals(1, results.size());
        assertEquals(3, results.get(0).getWorkouts().size());
    }

    @Test
    @DisplayName("Should return empty list when no plans match workout count range")
    void testFindByWorkoutCountRangeNoMatch() {
        List<Plan> results = planRepository.findByWorkoutCountRange(10, 20);
        
        assertTrue(results.isEmpty());
    }
}

