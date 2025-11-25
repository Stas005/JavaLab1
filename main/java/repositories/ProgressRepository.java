package repositories;

import model.Progress;

import java.util.Comparator;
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
}

