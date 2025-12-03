package model;


import exception.InvalidDataException;
import util.ExerciseUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public record Exercise(String name, int reps, int sets) implements Comparable<Exercise> {
    private static final Logger logger = Logger.getLogger(Exercise.class.getName());
    
    public Exercise {
        logger.info("Attempting to create Exercise with name='" + name + "', reps=" + reps + ", sets=" + sets);
        Map<String, String> errors = new HashMap<>();
        
        if (!ExerciseUtils.isValidName(name)) {
            errors.put("name", "cannot be empty or invalid (must be 1-100 characters)");
        }
        if (!ExerciseUtils.isValidReps(reps)) {
            errors.put("reps", "must be > 0 and <= 100");
        }
        if (!ExerciseUtils.isValidSets(sets)) {
            errors.put("sets", "must be > 0 and <= 10");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Exercise: " + errors);
            InvalidDataException exception = new InvalidDataException("Validation failed", errors);
            throw new RuntimeException(exception);
        }
        
        logger.info("Successfully created Exercise: " + name);
    }

    public static Exercise createExercise(String name, int reps, int sets) {
        if (ExerciseUtils.isValidName(name) && ExerciseUtils.isValidReps(reps) && ExerciseUtils.isValidSets(sets)) {
            try {
                return new Exercise(name, reps, sets);
            } catch (RuntimeException e) {
                if (e.getCause() instanceof InvalidDataException) {
                }
                return null;
            }
        }
        return null;
    }

    @Override
    public int compareTo(Exercise other) {
        if (other == null) {
            return 1;
        }
        if (this.name == null && other.name == null) {
            return 0;
        }
        if (this.name == null) {
            return -1;
        }
        if (other.name == null) {
            return 1;
        }
        return this.name.compareToIgnoreCase(other.name);
    }
}
