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
}

