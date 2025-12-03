package model;


import exception.InvalidDataException;
import util.WorkoutUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public record Workout(String title, int durationMinutes, Intensity intensity, List<Exercise> exercises)
        implements Comparable<Workout> {
    private static final Logger logger = Logger.getLogger(Workout.class.getName());
    
    public Workout {
        logger.info("Attempting to create Workout with title='" + title + "', durationMinutes=" + durationMinutes + ", intensity=" + intensity);
        Map<String, String> errors = new HashMap<>();
        
        if (!WorkoutUtils.isValidTitle(title)) {
            errors.put("title", "cannot be empty or invalid (must be 3-50 characters)");
        }
        if (!WorkoutUtils.isValidDuration(durationMinutes)) {
            errors.put("durationMinutes", "must be >= 5 and <= 180");
        }
        if (intensity == null) {
            errors.put("intensity", "cannot be null");
        }

        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Workout: " + errors);
            InvalidDataException exception = new InvalidDataException("Validation failed", errors);
            throw new RuntimeException(exception);
        }

        exercises = exercises == null ? List.of() : List.copyOf(exercises);
        logger.info("Successfully created Workout: " + title);
    }

    public static Workout createWorkout(String title, int durationMinutes, Intensity intensity, List<Exercise> exercises) {
        if (WorkoutUtils.isValidTitle(title) && WorkoutUtils.isValidDuration(durationMinutes) && intensity != null) {
            try {
                return new Workout(title, durationMinutes, intensity, exercises);
            } catch (RuntimeException e) {
                if (e.getCause() instanceof InvalidDataException) {
                }
                return null;
            }
        }
        return null;
    }

    public static Workout createWorkout(String title, int durationMinutes, String intensityString, List<Exercise> exercises) {
        Intensity parsed = WorkoutUtils.parseIntensity(intensityString);
        if (parsed != null && WorkoutUtils.isValidTitle(title) && WorkoutUtils.isValidDuration(durationMinutes)) {
            try {
                return new Workout(title, durationMinutes, parsed, exercises);
            } catch (RuntimeException e) {
                if (e.getCause() instanceof InvalidDataException) {
                }
                return null;
            }
        }
        return null;
    }

    @Override
    public int compareTo(Workout other) {
        if (other == null) {
            return 1;
        }
        if (this.title == null && other.title == null) {
            return 0;
        }
        if (this.title == null) {
            return -1;
        }
        if (other.title == null) {
            return 1;
        }
        return this.title.compareToIgnoreCase(other.title);
    }
}
