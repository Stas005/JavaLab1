package repositories;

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
}

