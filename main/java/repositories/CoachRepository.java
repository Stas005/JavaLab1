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

    public List<Coach> findByFirstName(String firstName) {
        logger.info("Searching coaches by first name: " + firstName);
        List<Coach> results = getAll().stream()
                .filter(coach -> coach.getFirstName() != null && 
                        coach.getFirstName().equalsIgnoreCase(firstName))
                .toList();
        logger.info("Found " + results.size() + " coach(es) with first name: " + firstName);
        return results;
    }

    public List<Coach> findByLastName(String lastName) {
        logger.info("Searching coaches by last name: " + lastName);
        List<Coach> results = getAll().stream()
                .filter(coach -> coach.getLastName() != null && 
                        coach.getLastName().equalsIgnoreCase(lastName))
                .toList();
        logger.info("Found " + results.size() + " coach(es) with last name: " + lastName);
        return results;
    }

    public List<Coach> findByExperienceRange(int min, int max) {
        logger.info("Searching coaches by experience range: " + min + " - " + max + " years");
        List<Coach> results = getAll().stream()
                .filter(coach -> {
                    int experience = coach.getExperienceYears();
                    return experience >= min && experience <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " coach(es) with experience between " + min + " and " + max + " years");
        return results;
    }
}

