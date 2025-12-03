package repositories;

import model.Client;
import model.Progress;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

public class ProgressRepository extends GenericRepository<Progress> {
    private static final Logger logger = Logger.getLogger(ProgressRepository.class.getName());
    private static final Comparator<Progress> DATE_COMPARATOR =
            Comparator.comparing(Progress::getDate, Comparator.nullsLast(Comparator.naturalOrder()));
    private static final Comparator<Progress> WEIGHT_COMPARATOR =
            Comparator.comparingDouble(Progress::getWeight);
    private static final Comparator<Progress> BMI_COMPARATOR =
            Comparator.comparingDouble(Progress::getBmi);

    public ProgressRepository() {
        super(ProgressRepository::identityForProgress);
    }

    public List<Progress> sortByDate(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting progress entries by date in " + effectiveOrder + " order");
        return sortWithComparator(DATE_COMPARATOR, effectiveOrder);
    }

    public List<Progress> sortByWeight(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting progress entries by weight in " + effectiveOrder + " order");
        return sortWithComparator(WEIGHT_COMPARATOR, effectiveOrder);
    }

    public List<Progress> sortByBmi(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting progress entries by BMI in " + effectiveOrder + " order");
        return sortWithComparator(BMI_COMPARATOR, effectiveOrder);
    }

    private static String identityForProgress(Progress progress) {
        if (progress == null || progress.getDate() == null || progress.getClient() == null) {
            return null;
        }
        return progress.getClient().getEmail() + "@" + progress.getDate().getTime();
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<Progress> findByClient(Client client) {
        logger.info("Searching progress entries by client: " + (client != null ? client.getFullName() : "null"));
        List<Progress> results = getAll().stream()
                .filter(progress -> progress.getClient() != null && progress.getClient().equals(client))
                .toList();
        logger.info("Found " + results.size() + " progress entry/entries for client: " + (client != null ? client.getFullName() : "null"));
        return results;
    }

    public List<Progress> findByDateRange(Date from, Date to) {
        logger.info("Searching progress entries by date range: " + from + " - " + to);
        List<Progress> results = getAll().stream()
                .filter(progress -> {
                    Date date = progress.getDate();
                    if (date == null) return false;
                    boolean afterFrom = from == null || !date.before(from);
                    boolean beforeTo = to == null || !date.after(to);
                    return afterFrom && beforeTo;
                })
                .toList();
        logger.info("Found " + results.size() + " progress entry/entries with date between " + from + " and " + to);
        return results;
    }

    public List<Progress> findByWeightRange(double min, double max) {
        logger.info("Searching progress entries by weight range: " + min + " - " + max + " kg");
        List<Progress> results = getAll().stream()
                .filter(progress -> {
                    double weight = progress.getWeight();
                    return weight >= min && weight <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " progress entry/entries with weight between " + min + " and " + max + " kg");
        return results;
    }

    public List<Progress> findByBmiRange(double min, double max) {
        logger.info("Searching progress entries by BMI range: " + min + " - " + max);
        List<Progress> results = getAll().stream()
                .filter(progress -> {
                    double bmi = progress.getBmi();
                    return bmi >= min && bmi <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " progress entry/entries with BMI between " + min + " and " + max);
        return results;
    }
}

