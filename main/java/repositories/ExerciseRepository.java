package repositories;

import model.Exercise;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class ExerciseRepository extends GenericRepository<Exercise> {
    private static final Logger logger = Logger.getLogger(ExerciseRepository.class.getName());
    private static final Comparator<Exercise> REPS_COMPARATOR =
            Comparator.comparingInt(Exercise::reps);
    private static final Comparator<Exercise> SETS_COMPARATOR =
            Comparator.comparingInt(Exercise::sets);

    public ExerciseRepository() {
        super(Exercise::name);
    }

    public List<Exercise> sortByReps(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting exercises by reps in " + effectiveOrder + " order");
        return sortWithComparator(REPS_COMPARATOR, effectiveOrder);
    }

    public List<Exercise> sortBySets(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting exercises by sets in " + effectiveOrder + " order");
        return sortWithComparator(SETS_COMPARATOR, effectiveOrder);
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<Exercise> findByNameContaining(String namePart) {
        logger.info("Searching exercises by name containing: " + namePart);
        List<Exercise> results = getAll().stream()
                .filter(exercise -> exercise.name() != null && 
                        exercise.name().toLowerCase().contains(namePart.toLowerCase()))
                .toList();
        logger.info("Found " + results.size() + " exercise(s) with name containing: " + namePart);
        return results;
    }

    public List<Exercise> findByRepsRange(int min, int max) {
        logger.info("Searching exercises by reps range: " + min + " - " + max);
        List<Exercise> results = getAll().stream()
                .filter(exercise -> {
                    int reps = exercise.reps();
                    return reps >= min && reps <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " exercise(s) with reps between " + min + " and " + max);
        return results;
    }

    public List<Exercise> findBySetsRange(int min, int max) {
        logger.info("Searching exercises by sets range: " + min + " - " + max);
        List<Exercise> results = getAll().stream()
                .filter(exercise -> {
                    int sets = exercise.sets();
                    return sets >= min && sets <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " exercise(s) with sets between " + min + " and " + max);
        return results;
    }
}

