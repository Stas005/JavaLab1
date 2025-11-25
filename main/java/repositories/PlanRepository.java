package repositories;

import model.Plan;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class PlanRepository extends GenericRepository<Plan> {
    private static final Logger logger = Logger.getLogger(PlanRepository.class.getName());
    private static final Comparator<Plan> START_DATE_COMPARATOR =
            Comparator.comparing(Plan::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()));
    private static final Comparator<Plan> WORKOUT_COUNT_COMPARATOR =
            Comparator.comparingInt(plan -> plan.getWorkouts() == null ? 0 : plan.getWorkouts().size());
    private static final Comparator<Plan> CLIENT_NAME_COMPARATOR =
            Comparator.comparing(plan -> normalizeClientName(plan), String.CASE_INSENSITIVE_ORDER);

    public PlanRepository() {
        super(PlanRepository::identityForPlan);
    }

    public List<Plan> sortByStartDate(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by start date in " + effectiveOrder + " order");
        return sortWithComparator(START_DATE_COMPARATOR, effectiveOrder);
    }

    public List<Plan> sortByWorkoutCount(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by workout count in " + effectiveOrder + " order");
        return sortWithComparator(WORKOUT_COUNT_COMPARATOR, effectiveOrder);
    }

    public List<Plan> sortByClientName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by client name in " + effectiveOrder + " order");
        return sortWithComparator(CLIENT_NAME_COMPARATOR, effectiveOrder);
    }

    private static String identityForPlan(Plan plan) {
        if (plan == null || plan.getStartDate() == null || plan.getClient() == null) {
            return null;
        }
        return plan.getClient().getEmail() + "@" + plan.getStartDate().getTime();
    }

    private static String normalizeClientName(Plan plan) {
        return plan != null && plan.getClient() != null ? plan.getClient().getFullName() : "";
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }
}

