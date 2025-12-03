package repositories;

import model.Exercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ExerciseRepository Search Methods Tests")
public class ExerciseRepositoryTest {
    private ExerciseRepository exerciseRepository;

    @BeforeEach
    void setUp() {
        exerciseRepository = new ExerciseRepository();
        
        exerciseRepository.add(Exercise.createExercise("Push-ups", 10, 3));
        exerciseRepository.add(Exercise.createExercise("Sit-ups", 15, 3));
        exerciseRepository.add(Exercise.createExercise("Squats", 12, 4));
        exerciseRepository.add(Exercise.createExercise("Push-ups Advanced", 20, 4));
        exerciseRepository.add(Exercise.createExercise("Pull-ups", 8, 3));
        exerciseRepository.add(Exercise.createExercise("Lunges", 12, 3));
    }

    @Test
    @DisplayName("Should find exercises by name containing")
    void testFindByNameContaining() {
        List<Exercise> results = exerciseRepository.findByNameContaining("Push");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(e -> 
            e.name() != null && e.name().toLowerCase().contains("push")));
    }

    @Test
    @DisplayName("Should find exercises by name containing case insensitive")
    void testFindByNameContainingCaseInsensitive() {
        List<Exercise> results = exerciseRepository.findByNameContaining("PUSH");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no exercises match name")
    void testFindByNameContainingNoMatch() {
        List<Exercise> results = exerciseRepository.findByNameContaining("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find exercises by reps range")
    void testFindByRepsRange() {
        List<Exercise> results = exerciseRepository.findByRepsRange(10, 15);
        
        assertEquals(4, results.size());
        assertTrue(results.stream().allMatch(e -> {
            int reps = e.reps();
            return reps >= 10 && reps <= 15;
        }));
    }

    @Test
    @DisplayName("Should find exercises with exact reps")
    void testFindByRepsRangeExact() {
        List<Exercise> results = exerciseRepository.findByRepsRange(12, 12);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(e -> e.reps() == 12));
    }

    @Test
    @DisplayName("Should return empty list when no exercises match reps range")
    void testFindByRepsRangeNoMatch() {
        List<Exercise> results = exerciseRepository.findByRepsRange(100, 200);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find exercises by sets range")
    void testFindBySetsRange() {
        List<Exercise> results = exerciseRepository.findBySetsRange(3, 4);
        
        assertEquals(6, results.size());
        assertTrue(results.stream().allMatch(e -> {
            int sets = e.sets();
            return sets >= 3 && sets <= 4;
        }));
    }

    @Test
    @DisplayName("Should find exercises with exact sets")
    void testFindBySetsRangeExact() {
        List<Exercise> results = exerciseRepository.findBySetsRange(4, 4);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(e -> e.sets() == 4));
    }

    @Test
    @DisplayName("Should return empty list when no exercises match sets range")
    void testFindBySetsRangeNoMatch() {
        List<Exercise> results = exerciseRepository.findBySetsRange(10, 20);
        
        assertTrue(results.isEmpty());
    }
}

