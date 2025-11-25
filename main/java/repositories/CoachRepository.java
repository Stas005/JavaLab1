package repositories;

import model.Coach;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class CoachRepository extends GenericRepository<Coach> {
    private static final Logger logger = Logger.getLogger(CoachRepository.class.getName());
    private static final Comparator<Coach> EXPERIENCE_COMPARATOR =
            Comparator.comparingInt(Coach::getExperienceYears);
    private static final Comparator<Coach> LAST_NAME_COMPARATOR =
            Comparator.comparing(coach -> normalize(coach.getLastName()), String.CASE_INSENSITIVE_ORDER);

    public CoachRepository() {
        super(Coach::getEmail);
    }

    public List<Coach> sortByExperience(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting coaches by experience in " + effectiveOrder + " order");
        return sortWithComparator(EXPERIENCE_COMPARATOR, effectiveOrder);
    }

    public List<Coach> sortByLastName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting coaches by last name in " + effectiveOrder + " order");
        return sortWithComparator(LAST_NAME_COMPARATOR, effectiveOrder);
    }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }
}

