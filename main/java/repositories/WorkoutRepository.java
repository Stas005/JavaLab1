package repositories;

import model.Exercise;
import model.Intensity;
import model.Workout;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class WorkoutRepository extends GenericRepository<Workout> {
    private static final Logger logger = Logger.getLogger(WorkoutRepository.class.getName());
    private static final Comparator<Workout> DURATION_COMPARATOR =
            Comparator.comparingInt(Workout::durationMinutes);
    private static final Comparator<Workout> INTENSITY_COMPARATOR =
            Comparator.comparing(workout -> intensityRank(workout.intensity()));

    public WorkoutRepository() {
        super(Workout::title);
    }

    public List<Workout> sortByDuration(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting workouts by duration in " + effectiveOrder + " order");
        return sortWithComparator(DURATION_COMPARATOR, effectiveOrder);
    }

    public List<Workout> sortByIntensity(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting workouts by intensity in " + effectiveOrder + " order");
        return sortWithComparator(INTENSITY_COMPARATOR, effectiveOrder);
    }

    private static Integer intensityRank(Intensity intensity) {
        return intensity == null ? Integer.MAX_VALUE : intensity.ordinal();
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<Workout> findByTitleContaining(String titlePart) {
        logger.info("Searching workouts by title containing: " + titlePart);
        List<Workout> results = getAll().stream()
                .filter(workout -> workout.title() != null && 
                        workout.title().toLowerCase().contains(titlePart.toLowerCase()))
                .toList();
        logger.info("Found " + results.size() + " workout(s) with title containing: " + titlePart);
        return results;
    }

    public List<Workout> findByDurationRange(int min, int max) {
        logger.info("Searching workouts by duration range: " + min + " - " + max + " minutes");
        List<Workout> results = getAll().stream()
                .filter(workout -> {
                    int duration = workout.durationMinutes();
                    return duration >= min && duration <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " workout(s) with duration between " + min + " and " + max + " minutes");
        return results;
    }

    public List<Workout> findByIntensity(Intensity intensity) {
        logger.info("Searching workouts by intensity: " + intensity);
        List<Workout> results = getAll().stream()
                .filter(workout -> workout.intensity() == intensity)
                .toList();
        logger.info("Found " + results.size() + " workout(s) with intensity: " + intensity);
        return results;
    }

    public List<Exercise> findExercisesInWorkouts() {
        logger.info("Searching for all exercises in workouts using flatMap");
        List<Exercise> results = getAll().stream()
                .flatMap(workout -> workout.exercises() != null ? workout.exercises().stream() : java.util.stream.Stream.empty())
                .distinct()
                .toList();
        logger.info("Found " + results.size() + " unique exercise(s) across all workouts");
        return results;
    }
}

