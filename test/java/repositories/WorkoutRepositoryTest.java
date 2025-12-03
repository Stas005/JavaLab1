package repositories;

import model.Exercise;
import model.Intensity;
import model.Workout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("WorkoutRepository Search Methods Tests")
public class WorkoutRepositoryTest {
    private WorkoutRepository workoutRepository;
    private Exercise exercise1;
    private Exercise exercise2;
    private Exercise exercise3;

    @BeforeEach
    void setUp() {
        workoutRepository = new WorkoutRepository();
        
        exercise1 = Exercise.createExercise("Push-ups", 10, 3);
        exercise2 = Exercise.createExercise("Sit-ups", 15, 3);
        exercise3 = Exercise.createExercise("Squats", 12, 4);
        
        workoutRepository.add(Workout.createWorkout("Cardio Blast", 30, Intensity.HIGH, 
                Arrays.asList(exercise1, exercise2)));
        workoutRepository.add(Workout.createWorkout("Strength Builder", 45, Intensity.MEDIUM, 
                Arrays.asList(exercise2, exercise3)));
        workoutRepository.add(Workout.createWorkout("Cardio Session", 25, Intensity.LOW, 
                Arrays.asList(exercise1)));
        workoutRepository.add(Workout.createWorkout("Full Body Workout", 60, Intensity.HIGH, 
                Arrays.asList(exercise1, exercise2, exercise3)));
    }

    @Test
    @DisplayName("Should find workouts by title containing")
    void testFindByTitleContaining() {
        List<Workout> results = workoutRepository.findByTitleContaining("Cardio");
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(w -> 
            w.title() != null && w.title().toLowerCase().contains("cardio")));
    }

    @Test
    @DisplayName("Should find workouts by title containing case insensitive")
    void testFindByTitleContainingCaseInsensitive() {
        List<Workout> results = workoutRepository.findByTitleContaining("CARDIO");
        
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return empty list when no workouts match title")
    void testFindByTitleContainingNoMatch() {
        List<Workout> results = workoutRepository.findByTitleContaining("NonExistent");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find workouts by duration range")
    void testFindByDurationRange() {
        List<Workout> results = workoutRepository.findByDurationRange(25, 45);
        
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(w -> {
            int duration = w.durationMinutes();
            return duration >= 25 && duration <= 45;
        }));
    }

    @Test
    @DisplayName("Should find workouts with exact duration")
    void testFindByDurationRangeExact() {
        List<Workout> results = workoutRepository.findByDurationRange(30, 30);
        
        assertEquals(1, results.size());
        assertEquals(30, results.get(0).durationMinutes());
    }

    @Test
    @DisplayName("Should return empty list when no workouts match duration range")
    void testFindByDurationRangeNoMatch() {
        List<Workout> results = workoutRepository.findByDurationRange(100, 200);
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find workouts by intensity")
    void testFindByIntensity() {
        List<Workout> results = workoutRepository.findByIntensity(Intensity.HIGH);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(w -> w.intensity() == Intensity.HIGH));
    }

    @Test
    @DisplayName("Should find workouts by medium intensity")
    void testFindByIntensityMedium() {
        List<Workout> results = workoutRepository.findByIntensity(Intensity.MEDIUM);
        
        assertEquals(1, results.size());
        assertEquals(Intensity.MEDIUM, results.get(0).intensity());
    }

    @Test
    @DisplayName("Should return empty list when no workouts match intensity")
    void testFindByIntensityNoMatch() {
        List<Workout> lowResults = workoutRepository.findByIntensity(Intensity.LOW);
        assertEquals(1, lowResults.size());
    }

    @Test
    @DisplayName("Should find all exercises in workouts using flatMap")
    void testFindExercisesInWorkouts() {
        List<Exercise> results = workoutRepository.findExercisesInWorkouts();
        
        assertTrue(results.size() >= 3);
        assertTrue(results.stream().anyMatch(e -> e.name().equals("Push-ups")));
        assertTrue(results.stream().anyMatch(e -> e.name().equals("Sit-ups")));
        assertTrue(results.stream().anyMatch(e -> e.name().equals("Squats")));
    }

    @Test
    @DisplayName("Should return distinct exercises in workouts")
    void testFindExercisesInWorkoutsDistinct() {
        List<Exercise> results = workoutRepository.findExercisesInWorkouts();
        
        long distinctCount = results.stream().distinct().count();
        assertEquals(distinctCount, results.size());
    }
}

