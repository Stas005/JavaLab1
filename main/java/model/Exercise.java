package model;


import util.ExerciseUtils;

public record Exercise(String name, int reps, int sets) implements Comparable<Exercise> {
    public Exercise {
        if (!ExerciseUtils.isValidName(name))
            throw new IllegalArgumentException("");
        if (!ExerciseUtils.isValidReps(reps))
            throw new IllegalArgumentException("");
        if (!ExerciseUtils.isValidSets(sets))
            throw new IllegalArgumentException("");
    }

    public static Exercise createExercise(String name, int reps, int sets) {
        if (ExerciseUtils.isValidName(name) && ExerciseUtils.isValidReps(reps) && ExerciseUtils.isValidSets(sets)) {
            return new Exercise(name, reps, sets);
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
